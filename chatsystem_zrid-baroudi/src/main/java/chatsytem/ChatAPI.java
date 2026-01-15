package chatsytem;

import javax.swing.SwingUtilities;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ChatAPI {

    private volatile String myLogin;

    // Toutes les fenêtres de chat ouvertes (thread-safe)
    private final Set<ChatFrame> openFrames = ConcurrentHashMap.newKeySet();
    private final DBrequetes db;
    public ChatAPI(String myLogin, DBrequetes db) {
        this.myLogin = myLogin;
        this.db = db;
    }


    public void setMyLogin(String myLogin) {
        if (myLogin == null || myLogin.isBlank()) return;
        this.myLogin = myLogin.trim();

        for (ChatFrame f : openFrames) {
            if (f != null && f.isDisplayable()) {
                // met à jour local + envoie RENAME au distant
                f.notifyMyLoginChanged(this.myLogin);
            }
        }

        openFrames.removeIf(f -> f == null || !f.isDisplayable());
    }


    /** API: ouvrir une fenêtre de chat vers un login (ex: "Kenza") */
    public void openChatWith(String targetLogin) throws IOException {
        InetAddress ip = ContactList.getInstance().getIp(targetLogin);
        Integer port = ContactList.getInstance().getTCPport(targetLogin);

        if (ip == null || port == null) {
            throw new IllegalArgumentException("User not found: " + targetLogin);
        }

        Socket sock = new Socket(ip.getHostAddress(), port);


        SwingUtilities.invokeLater(() -> {
            ChatFrame frame = new ChatFrame(
                    "Chat : " + myLogin + " -> " + targetLogin,
                    sock,
                    myLogin,
                    targetLogin, db
            );

            registerFrame(frame);
            frame.setVisible(true);
        });
    }

    /** API: appelée par le serveur TCP quand une socket entrante arrive */
    public void onIncomingChat(Socket sock) {
        SwingUtilities.invokeLater(() -> {
            ChatFrame frame = new ChatFrame("Incoming chat", sock, myLogin, null,db);

            registerFrame(frame);
            frame.setVisible(true);
        });
    }

    /** Enregistre la fenêtre et la retire automatiquement quand elle se ferme */
    private void registerFrame(ChatFrame frame) {
        openFrames.add(frame);

        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                openFrames.remove(frame);
            }

            @Override
            public void windowClosing(WindowEvent e) {
                openFrames.remove(frame);
            }
        });
    }
}
