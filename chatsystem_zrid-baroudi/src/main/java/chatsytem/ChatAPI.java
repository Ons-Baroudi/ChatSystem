package chatsytem;

import javax.swing.SwingUtilities;
import java.net.InetAddress;
import java.net.Socket;

public class ChatAPI {

    private final String myLogin;

    public ChatAPI(String myLogin) {
        this.myLogin = myLogin;
    }

    /** API: ouvrir une fenêtre de chat vers un login (ex: "Kenza") */
    public void openChatWith(String targetLogin) throws Exception {
        InetAddress ip = ContactList.getInstance().getIp(targetLogin);
        Integer port = ContactList.getInstance().getTCPport(targetLogin);

        if (ip == null || port == null) {
            throw new IllegalArgumentException("User not found: " + targetLogin);
        }

        Socket sock = new Socket(ip.getHostAddress(), port);

        SwingUtilities.invokeLater(() -> {
            ChatFrame frame = new ChatFrame(
                    "Chat: " + myLogin + " -> " + targetLogin,
                    sock,
                    myLogin,
                    targetLogin // affichage initial, confirmé après HELLO
            );
            frame.setVisible(true);
        });
    }

    /** API: appelée par le serveur TCP quand une socket entrante arrive */
    public void onIncomingChat(Socket sock) {
        SwingUtilities.invokeLater(() -> {
            // other sera découvert via HELLO handshake dans ChatFrame :contentReference[oaicite:5]{index=5}
            ChatFrame frame = new ChatFrame("Incoming chat", sock, myLogin, null);
            frame.setVisible(true);
        });
    }
}
