package chatsytem;

import javax.swing.SwingUtilities;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ChatAPI {

    private volatile String myLogin;
    private final DBrequetes db;

    // ✅ une seule fenêtre par IP distante
    private final Map<String, ChatFrame> framesByPeerIp = new ConcurrentHashMap<>();

    // ✅ évite la course: "je clique openChat" mais la connexion entrante arrive avant que la frame soit enregistrée
    private final Map<String, Boolean> pendingPeers = new ConcurrentHashMap<>();

    public ChatAPI(String myLogin, DBrequetes db) {
        this.myLogin = myLogin;
        this.db = db;
    }

    public void setMyLogin(String myLogin) {
        if (myLogin == null || myLogin.isBlank()) return;
        this.myLogin = myLogin.trim();

        for (ChatFrame f : framesByPeerIp.values()) {
            if (f != null && f.isDisplayable()) {
                f.notifyMyLoginChanged(this.myLogin);
            }
        }
        framesByPeerIp.entrySet().removeIf(e -> e.getValue() == null || !e.getValue().isDisplayable());
    }

    public void openChatWith(String targetLogin) throws Exception {
        InetAddress ip = ContactList.getInstance().getIp(targetLogin);
        Integer port = ContactList.getInstance().getTCPport(targetLogin);

        if (ip == null || port == null) {
            throw new IllegalArgumentException("User not found: " + targetLogin);
        }

        String peerIp = ip.getHostAddress();

        // ✅ si déjà ouvert, focus et stop
        ChatFrame existing = framesByPeerIp.get(peerIp);
        if (existing != null && existing.isDisplayable()) {
            SwingUtilities.invokeLater(() -> { existing.toFront(); existing.requestFocus(); });
            return;
        }

        // ✅ marque en "pending" avant d'ouvrir la socket (évite double fenêtre si une entrante arrive pendant)
        pendingPeers.put(peerIp, true);

        Socket sock = null;
        try {
            sock = new Socket(peerIp, port);

            Socket finalSock = sock;
            SwingUtilities.invokeLater(() -> {
                ChatFrame frame = new ChatFrame(
                        "Chat : " + myLogin + " -> " + targetLogin,
                        finalSock,
                        myLogin,
                        targetLogin,
                        db
                );
                registerFrame(peerIp, frame);
                pendingPeers.remove(peerIp);
                frame.setVisible(true);
            });

        } catch (Exception e) {
            pendingPeers.remove(peerIp);
            if (sock != null) try { sock.close(); } catch (IOException ignored) {}
            throw e;
        }
    }

    public void onIncomingChat(Socket sock) {
        String peerIp = sock.getInetAddress().getHostAddress();

        // ✅ si on a déjà une discussion (ou une ouverture en cours), on refuse la nouvelle connexion
        ChatFrame existing = framesByPeerIp.get(peerIp);
        if ((existing != null && existing.isDisplayable()) || pendingPeers.containsKey(peerIp)) {
            try { sock.close(); } catch (IOException ignored) {}
            if (existing != null) {
                SwingUtilities.invokeLater(() -> { existing.toFront(); existing.requestFocus(); });
            }
            return;
        }

        SwingUtilities.invokeLater(() -> {
            ChatFrame frame = new ChatFrame("Incoming chat", sock, myLogin, null, db);
            registerFrame(peerIp, frame);
            frame.setVisible(true);
        });
    }

    private void registerFrame(String peerIp, ChatFrame frame) {
        framesByPeerIp.put(peerIp, frame);

        frame.addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent e) {
                framesByPeerIp.remove(peerIp, frame);
            }
            @Override public void windowClosing(WindowEvent e) {
                framesByPeerIp.remove(peerIp, frame);
            }
        });
    }
}
