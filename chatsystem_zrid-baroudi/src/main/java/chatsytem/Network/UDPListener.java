package chatsytem.Network;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

/**
 * Utilitaire d'envoi UDP.
 **/
public class UDPListener {

    /**
     * Port UDP commun (constante partagée).
     * static : commun à toutes les instances
     * final  : constant
     */
    protected static final int PORT = 4450;

    /**
     * Envoie un message UDP vers 127.0.0.1:PORT.
     *
     * @param payload message texte à envoyer
     * @throws IOException si la résolution d'adresse ou l'envoi échoue
     */
    public void sendMessage(String payload) throws IOException {
        InetAddress destination = InetAddress.getByName("127.0.0.1"); // local uniquement
        byte[] data = payload.getBytes(StandardCharsets.UTF_8);

        DatagramPacket packet = new DatagramPacket(data, data.length, destination, PORT);

        // Socket éphémère : ouverture/envoi/fermeture automatique
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.send(packet);
        }
    }
}
