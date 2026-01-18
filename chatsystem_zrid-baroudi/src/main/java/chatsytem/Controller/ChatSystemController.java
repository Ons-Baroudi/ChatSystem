package chatsytem.Controller;

import chatsytem.DataBase.DBinit;
import chatsytem.DataBase.DBrequetes;
import chatsytem.Model.ModelListener;
import chatsytem.Model.ModelResponse;
import chatsytem.Network.BroadcastSender;
import chatsytem.Network.NetworkUtils;
import chatsytem.Network.TCPServer;
import chatsytem.Network.UDPListenerThread;
import chatsytem.Service.ChatAPI;
import chatsytem.Service.ContactList;
import chatsytem.UI.MainView;
import chatsytem.UI.ViewGetLogin;

import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.io.File;
import java.net.InetAddress;
import java.net.SocketException;
import java.util.List;

/**
 * Contrôleur principal de l'application ChatSystem.
 *
 * Responsabilités :
 * - Initialiser la base de données (connexion + requêtes utilitaires)
 * - Gérer le cycle de vie UI (Login -> MainView)
 * - Démarrer/arrêter l'infrastructure réseau (TCP/UDP + broadcast)
 * - Servir de pont entre la Vue (UI) et le Modèle (Control/DB)
 */
public class ChatSystemController implements ModelListener {

    // =========================
    // Constantes / dépendances
    // =========================
    private final int tcpPort;
    private final Control ctrl = new Control();
    private final BroadcastSender sender = new BroadcastSender();

    // =========================
    // État applicatif
    // =========================

    private String login;
    private String myIpStr;

    // =========================
    // Composants réseau / chat
    // =========================

    private ChatAPI chatApi;
    private TCPServer tcpServer;
    private Thread tcpThread;
    private UDPListenerThread udpListener;
    private Thread udpThread;

    // =========================
    // UI
    // =========================


    private ViewGetLogin loginView;
    private MainView mainView;
    private Timer refreshTimer;

    // =========================
    // Base de données
    // =========================

    private DBinit db;
    private String dbPath;
    private DBrequetes dbReq;

    //============== Constructeurs et methodes ===============//


    /**
     * Construit le contrôleur en fixant le port TCP local.
     *
     * @param tcpPort port TCP sur lequel le serveur local écoutera.
     */
    public ChatSystemController(int tcpPort) {
        this.tcpPort = tcpPort;
    }

    /**
     * Callback du modèle (DBinit) : notifie le contrôleur des succès/erreurs de la DB.
     * En cas d'échec : affiche un popup si une UI existe, sinon stderr, puis quitte.
     *
     * @param response résultat d'une action modèle (succès/erreur + message).
     */
    @Override
    public void callModelResponse(ModelResponse response) {
        if (!response.isSuccess()) {
            if (loginView != null) loginView.displayErrorPopup(response.getMessage());
            else if (mainView != null) mainView.displayErrorPopup(response.getMessage());
            else System.err.println("DB error: " + response.getMessage());

            System.exit(0);
            return;
        }

        System.out.println("DB: " + response.getMessage());
    }


    /**
     * Point d'entrée côté contrôleur.
     * Initialise la base de données puis affiche l'UI de login.
     */
    public void start() {
        initDatabase();
        showLoginView();
    }


    /**
     * Initialise la DB (singleton DBinit + DBrequetes) et ouvre la connexion SQLite.

     */
    private void initDatabase() {
        db = DBinit.getInstance();
        db.addListener(this);

        dbPath = System.getProperty("user.home") + File.separator + "chatSystem.db";
        System.out.println("DB path = " + dbPath);

        dbReq = new DBrequetes(dbPath);
        db.connect(dbPath);

    }


    /**
     * Affiche la fenêtre de login et branche le callback qui recevra le pseudo saisi.
     */
    private void showLoginView() {
        SwingUtilities.invokeLater(() -> {
            loginView = new ViewGetLogin("ChatSystem - Login");
            loginView.addObserver(this::onLoginSubmitted);
            loginView.setVisible(true);
        });
    }


    /**
     * Callback appelé quand l'utilisateur soumet son pseudo dans la ViewGetLogin.
     * - Valide l'entrée
     * - Récupère l'IP locale
     * - Enregistre le login côté modèle (Control)
     * - Insère l'utilisateur en DB
     * - Ferme l'écran login et démarre réseau + UI principale
     *
     * @param username pseudo saisi dans l'écran login.
     */
    private void onLoginSubmitted(String username) {
        String chosen = (username == null) ? "" : username.trim();
        if (chosen.isEmpty()) {
            loginView.displayErrorPopup("Username cannot be empty.");
            return;
        }


        if (chosen.length() < 3) {
            loginView.displayErrorPopup("Login is too short. Minimum is 3 characters.");
            return;
        }
        if (chosen.length() > 16) {
            loginView.displayErrorPopup("Login is too long. Maximum is 16 characters.");
            return;
        }

        try {
            InetAddress myIp = NetworkUtils.getRealLocalIP();

            boolean ok = ctrl.create_login(chosen, myIp);
            if (!ok) {

                loginView.displayErrorPopup("Login already used. Choose another one.");
                return;
            }

            this.login = chosen;
            this.myIpStr = myIp.getHostAddress();

            dbReq.insertUser(myIpStr, login);

            loginView.dispose();
            bootNetworkAndUI(myIp);

        } catch (Exception e) {
            loginView.displayErrorPopup("Startup failed: " + e.getMessage());
        }
    }


    /**
     * Démarre l'infrastructure réseau (TCP/UDP + broadcast JOIN) puis la MainView.
     *
     * @param myIp IP locale détectée (utilisée pour broadcast JOIN).
     * @throws Exception si un composant réseau ne démarre pas correctement.
     */
    private void bootNetworkAndUI(InetAddress myIp) throws Exception {
        initChatApi();
        startTcpServer();
        startUdpListener();

        sender.sendJoin(login, myIp, tcpPort);


        SwingUtilities.invokeLater(() -> {
            initMainView();
            startRefreshTimer();
        });
    }

    /**
     * Initialise l'API de chat (accès aux fenêtres, messages, DB, etc.).
     */
    private void initChatApi() {
        chatApi = new ChatAPI(login, dbReq);
    }

    /**
     * Démarre le serveur TCP qui recevra les demandes de chat entrantes.
     * Le serveur est lancé dans un thread daemon.
     */
    private void startTcpServer() {
        tcpServer = new TCPServer(tcpPort, chatApi);

        tcpThread = new Thread(() -> {
            try {
                tcpServer.startListening();
            } catch (Exception e) {
                System.err.println("TCP server stopped: " + e.getMessage());
            }
        }, "tcp-server-thread");

        tcpThread.setDaemon(true);
        tcpThread.start();
    }

    /**
     * Démarre le listener UDP (découverte des utilisateurs via broadcast).
     * Le listener est lancé dans un thread daemon.
     */
    private void startUdpListener() throws SocketException {
        udpListener = new UDPListenerThread(login, tcpPort);

        udpThread = new Thread(udpListener, "udp-listener-thread");
        udpThread.setDaemon(true);
        udpThread.start();
    }

    /**
     * Initialise la vue principale, branche les observers (ouvrir chat, rename),
     * et enregistre un hook de fermeture pour nettoyer l'état (DB + threads).
     */
    private void initMainView() {
        mainView = new MainView("ChatSystem", login);

        mainView.addObserver(new MainView.Observer() {
            @Override
            public void onInitiateConnection(String username) {
                openChat(username);
            }

            @Override
            public void onChangeUsername(String newUsername) {
                rename(newUsername);
            }
        });

        mainView.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                shutdownAndDeleteUser();
            }
        });

        mainView.setTextFieldUsername(login);
        mainView.run();
    }

    /**
     * Démarre le timer Swing qui rafraîchit périodiquement la liste des utilisateurs
     * dans la MainView.
     */
    private void startRefreshTimer() {
        refreshTimer = new Timer(1000, e -> refreshUsers());
        refreshTimer.start();
    }

    /**
     * Ouvre (ou focus) une fenêtre de chat vers l'utilisateur cible.
     * Récupère l'IP via ContactList puis laisse ChatAPI gérer l'ouverture.
     *
     * @param target pseudo de l'utilisateur distant.
     */
    private void openChat(String target) {
        try {
            InetAddress targetIP = ContactList.getInstance().getIp(target);
            if (targetIP == null) {
                if (mainView != null) mainView.displayErrorPopup("User not found: " + target);
                return;
            }

            String targetIpStr = targetIP.getHostAddress();
            dbReq.getOrCreateConversation(myIpStr, targetIpStr);
            chatApi.openChatWith(target);

        } catch (Exception e) {
            if (mainView != null) mainView.displayErrorPopup("Open chat failed: " + e.getMessage());
        }
    }

    /**
     * Renomme l'utilisateur local :
     * - Valide l'entrée
     * - Met à jour le modèle (Control)
     * - Broadcast RENAME
     * - Met à jour ChatAPI (pour refléter "me" dans les chats)
     * - Met à jour la UI
     * - Met à jour la DB
     *
     * @param newLogin nouveau pseudo demandé.
     */
    private void rename(String newLogin) {
        String wanted = (newLogin == null) ? "" : newLogin.trim();

        if (wanted.isEmpty()) {
            if (mainView != null) mainView.displayErrorPopup("Username cannot be empty.");
            if (mainView != null) mainView.setTextFieldUsername(login);
            return;
        }

        if (wanted.length() < 3) {
            if (mainView != null) mainView.displayErrorPopup("Login is too short. Minimum is 3 characters.");
            if (mainView != null) mainView.setTextFieldUsername(login);
            return;
        }
        if (wanted.length() > 16) {
            if (mainView != null) mainView.displayErrorPopup("Login is too long. Maximum is 16 characters.");
            if (mainView != null) mainView.setTextFieldUsername(login);
            return;
        }

        if (wanted.equals(login)) {
            if (mainView != null) mainView.setTextFieldUsername(login);
            return;
        }

        try {
            InetAddress myIp = NetworkUtils.getRealLocalIP();

            boolean updated = ctrl.update_login(login, wanted, myIp);
            if (!updated) {
                if (mainView != null) mainView.displayErrorPopup("Login already used. Choose another one.");
                if (mainView != null) mainView.setTextFieldUsername(login);
                return;
            }
            sender.sendRename(login, wanted);
            login = wanted;
            chatApi.setMyLogin(login);
            if (mainView != null) mainView.setTextFieldUsername(login);
            String ipStr = myIp.getHostAddress();
            dbReq.updateUserLogin(ipStr, login);

        } catch (Exception e) {
            if (mainView != null) mainView.displayErrorPopup("Rename failed: " + e.getMessage());
            if (mainView != null) mainView.setTextFieldUsername(login);
        }
    }


    /**
     * Rafraîchit la liste des utilisateurs depuis ContactList vers la MainView.
     * Le contrôleur exclut généralement l'utilisateur local (la view peut le faire aussi).
     */
    private void refreshUsers() {
        if (mainView == null) return;

        List<String> users = ContactList.getInstance().getAllLogins();
        mainView.refreshUserList(users, login, null);
    }

    /**
     * Nettoie l'état lors de la fermeture de l'application :

     * - suppression de l'utilisateur en DB
     * - arrêt du timer
     * - quitte le programme
     */
    private void shutdownAndDeleteUser() {
        try {
            InetAddress myIp = NetworkUtils.getRealLocalIP();
            String ipStr = myIp.getHostAddress();

            try {
                sender.sendLeave(login);
            } catch (Exception ignored) {
            }

            boolean deleted = dbReq.deleteUser(ipStr);
            System.out.println("DB delete user: ip=" + ipStr + " deleted=" + deleted);

            if (refreshTimer != null) refreshTimer.stop();


        } catch (Exception ex) {
            System.err.println("Shutdown failed: " + ex.getMessage());
        } finally {
            System.exit(0);
        }
    }


}
