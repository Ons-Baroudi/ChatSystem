package chatsytem;

import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.io.File;
import java.net.InetAddress;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

public class ChatSystemController implements  ModelListener{

    private final int tcpPort;

    private final Control ctrl = new Control();
    private final BroadcastSender sender = new BroadcastSender();

    private String login;

    private ChatAPI chatApi;
    private TCPServer tcpServer;
    private Thread tcpThread;

    private UDPListenerThread udpListener;
    private Thread udpThread;

    private ViewGetLogin loginView;
    private MainView mainView;

    private Timer refreshTimer;
    private DBinit db;
    private String dbPath;
    private DBrequetes dbReq;
    private String myIpStr;

    public ChatSystemController(int tcpPort) {
        this.tcpPort = tcpPort;
    }

    //gestion de la database
    @Override
    public void callModelResponse(ModelResponse response) {
        if (!response.isSuccess()) {
            // si une UI existe -> popup, sinon stderr
            if (loginView != null) loginView.displayErrorPopup(response.getMessage());
            else if (mainView != null) mainView.displayErrorPopup(response.getMessage());
            else System.err.println("DB error: " + response.getMessage());

            // tu peux quitter si tu veux
            System.exit(0);
        } else {
            System.out.println("DB: " + response.getMessage());
        }
    }

    /** Lance l'appli UI: affiche la fenêtre login */
    public void start() {
        db = DBinit.getInstance();
        db.addListener(this);
        dbPath= System.getProperty("user.home")+ File.separator+ "chatSystem.db";
        System.out.println("DB path = " + dbPath);
        dbReq = new DBrequetes(dbPath);
        db.connect(dbPath);

        try (java.sql.Connection c = java.sql.DriverManager.getConnection("jdbc:sqlite:" + dbPath);
             java.sql.Statement st = c.createStatement();
             java.sql.ResultSet rs = st.executeQuery(
                     "SELECT name FROM sqlite_master WHERE type='table' ORDER BY name"
             )) {

            System.out.println("=== Tables ===");
            while (rs.next()) {
                System.out.println(rs.getString(1));
            }
            System.out.println("==============");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        SwingUtilities.invokeLater(() -> {
            loginView = new ViewGetLogin("ChatSystem - Login");
            loginView.addObserver(username -> onLoginSubmitted(username));
            loginView.setVisible(true);
        });
    }

    /** Callback ViewGetLogin */
    private void onLoginSubmitted(String username) {

        String chosen = (username == null) ? "" : username.trim();
        if (chosen.isEmpty()) {
            loginView.displayErrorPopup("Username cannot be empty.");
            return;
        }

        try {
            InetAddress myIp = NetworkUtils.getRealLocalIP();
            boolean ok = ctrl.create_login(chosen, myIp);
            if (!ok) {
                loginView.displayErrorPopup("Login already used. Choose another one.");
                return;
            }

            // login validé
            this.login = chosen;


//ajout à la dn  (mettre plus tard dans une fonction)
            myIpStr = myIp.getHostAddress();

            dbReq.insertUser(myIpStr, login);
            //


            // fermer login view
            loginView.dispose();

            // démarrer toute l'infra + ouvrir MainView
            bootNetworkAndUI(myIp);

        } catch (Exception e) {
            loginView.displayErrorPopup("Startup failed: " + e.getMessage());
        }
    }
    private void shutdownAndDeleteUser() {
        try {
            InetAddress myIp = NetworkUtils.getRealLocalIP();
            String myIpStr = myIp.getHostAddress();

            // 1) Broadcast LEAVE pour que les autres te retirent de leur liste (optionnel mais recommandé)
            try {
                sender.sendLeave(login);
                // à coder côté BroadcastSender + UDPListener
            } catch (Exception ignored) {}

            // 2) Supprimer en base
            boolean deleted = dbReq.deleteUser(myIpStr);
            System.out.println("DB delete user: ip=" + myIpStr + " deleted=" + deleted);

            // 3) Arrêter les threads proprement (si tu as des flags stop)
            if (refreshTimer != null) refreshTimer.stop();
            // udpListener.stop(); tcpServer.stop(); etc... si tu as ces méthodes

        } catch (Exception ex) {
            System.err.println("Shutdown failed: " + ex.getMessage());
        } finally {
            System.exit(0);
        }
    }

    private void bootNetworkAndUI(InetAddress myIp) throws Exception {

        // API Chat (ouvrira des ChatFrame)
        chatApi = new ChatAPI(login,dbReq);


        // TCP server (incoming chats) -> délègue à ChatAPI
        tcpServer = new TCPServer(tcpPort, chatApi); // ton constructeur actuel :contentReference[oaicite:0]{index=0}
        tcpThread = new Thread(() -> {
            try {
                tcpServer.startListening();
            } catch (Exception e) {
                System.err.println("TCP server stopped: " + e.getMessage());
            }
        });
        tcpThread.setDaemon(true);
        tcpThread.start();

        // UDP listener (discovery)
        udpListener = new UDPListenerThread(login, tcpPort);
        udpThread = new Thread(udpListener);
        udpThread.setDaemon(true);
        udpThread.start();

        // Broadcast JOIN
        sender.sendJoin(login, myIp, tcpPort);

        // UI principale
        SwingUtilities.invokeLater(() -> {
            mainView = new MainView("ChatSystem", login); // ton constructeur :contentReference[oaicite:1]{index=1}

            mainView.addObserver(new MainView.Observer() {
                @Override public void onInitiateConnection(String username) {
                    openChat(username);
                }

                @Override public void onChangeUsername(String newUsername) {
                    rename(newUsername);
                }


            });
            mainView.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    shutdownAndDeleteUser();
                }
            });


            mainView.setTextFieldUsername(login); // tu l'as déjà :contentReference[oaicite:2]{index=2}
            mainView.run(); // ton MainView implémente Runnable :contentReference[oaicite:3]{index=3}

            // Refresh automatique de la liste (toutes les 1s)
            refreshTimer = new Timer(1000, e -> refreshUsers());
            refreshTimer.start();
        });
    }

    /** Ouvre une fenêtre de chat vers target */
    private void openChat(String target) {
        try {
            InetAddress targetIP=ContactList.getInstance().getIp(target);
            if (targetIP ==null) {
                if (mainView!=null ) mainView.displayErrorPopup("user not found" + target);
                return;
            }
            String tarIPstring= targetIP.getHostAddress();

            int convID=dbReq.getOrCreateConversation(myIpStr,tarIPstring);

            chatApi.openChatWith(target); // :contentReference[oaicite:4]{index=4}
        } catch (Exception e) {
            if (mainView != null) mainView.displayErrorPopup("Open chat failed: " + e.getMessage());
        }
    }

    /** Rename depuis MainView */
    private void rename(String newLogin) {
        String wanted = (newLogin == null) ? "" : newLogin.trim();
        if (wanted.isEmpty()) {
            if (mainView != null) mainView.displayErrorPopup("Username cannot be empty.");
            return;
        }

        try {
            InetAddress myIp = NetworkUtils.getRealLocalIP();
            boolean updated = ctrl.update_login(login, newLogin, myIp);
            chatApi.setMyLogin(newLogin);

            if (!updated) return;

            sender.sendRename(login, newLogin);   // si tu broadcast rename
            login = newLogin;

// IMPORTANT : met à jour les chats ouverts (header + "me")
            chatApi.setMyLogin(login);

// et mets à jour le champ username dans MainView si besoin
            mainView.setTextFieldUsername(login);
            //ajout dans la base de donnes
            String myIpStr = myIp.getHostAddress();
            boolean okDb = dbReq.updateUserLogin(myIpStr, login);

          /*  boolean updated = ctrl.update_login(login, wanted, myIp);
            if (!updated) {
                if (mainView != null) mainView.displayErrorPopup("Login already used.");
                mainView.setTextFieldUsername(login); // reset UI
                return;
            }

            sender.sendRename(login, wanted);
            login = wanted;

            // IMPORTANT: ChatAPI contient myLogin -> il faut l'actualiser (voir patch plus bas)
            chatApi.setMyLogin(login);

            if (mainView != null) {
                mainView.setTextFieldUsername(login);
                mainView.displayInformationPopup("Username changed to: " + login);
            }*/

        } catch (Exception e) {
            if (mainView != null) mainView.displayErrorPopup("Rename failed: " + e.getMessage());
        }
    }

    /** Refresh la liste depuis ContactList -> MainView.refreshUserList(...) */
    private void refreshUsers() {
        if (mainView == null) return;

        List<String> users = ContactList.getInstance().getAllLogins(); // on ajoute cette méthode
        mainView.refreshUserList(users, login, null); // busyUsers = null :contentReference[oaicite:5]{index=5}
    }

}
