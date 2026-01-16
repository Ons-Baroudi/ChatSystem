package chatsytem.Network;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

/**
 * Envoi des messages "broadcast" UDP (JOIN / RENAME / LEAVE / WHOIAM / LOGINCONFLICT).
 **/
public class BroadcastSender {

    /** Adresse de broadcast IPv4 "limitée" (sur le LAN). */
    private static final String BROADCAST_IPV4 = "255.255.255.255";

    /**
     * Envoie un payload UDP en broadcast sur UDPListener.PORT.
     *
     * @param payload message à envoyer
     * @throws IOException si l'envoi échoue
     */
    void sendMessage(String payload) throws IOException {
        byte[] data = payload.getBytes(StandardCharsets.UTF_8);

        InetAddress broadcast = InetAddress.getByName(BROADCAST_IPV4);

        DatagramPacket packet = new DatagramPacket(data, data.length, broadcast, UDPListener.PORT);

        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setBroadcast(true);
            socket.send(packet);
        }

        System.out.println("BC sent: " + payload);
    }

    // Le singleton ContactList garantit l’unicité dans LA JVM locale, pas entre deux machines.
    // Chaque machine a sa propre ContactList (singleton par process, pas par réseau).
    public void sendLoginConflict(String login, InetAddress conflictedIP) throws IOException {
        sendMessage("LOGINCONFLICT;" + login + ";" + conflictedIP.getHostAddress());
    }

    public void sendJoin(String login, InetAddress userIPaddress, int TCP_PORT) throws IOException {
        // Note: userIPaddress sera convertie en texte via toString() si on concatène directement.
        // On force donc getHostAddress() pour éviter "/192.168.1.10".
        sendMessage("JOIN;" + login + ";" + userIPaddress.getHostAddress() + ";" + TCP_PORT);
    }

    public void sendRename(String oldLogin, String newLogin) throws IOException {
        sendMessage("RENAME;" + oldLogin + ";" + newLogin);
    }

    public void sendLeave(String login) throws IOException {
        sendMessage("LEAVE;" + login);
    }

    public void sendWhoIAM(String login, InetAddress userIPaddress, int TCP_PORT) throws IOException {
        sendMessage("WHOIAM;" + login + ";" + userIPaddress.getHostAddress() + ";" + TCP_PORT);
    }
}
