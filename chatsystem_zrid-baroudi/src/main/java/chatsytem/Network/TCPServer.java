package chatsytem.Network;

import chatsytem.Service.ChatAPI;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;

/**
 * Serveur TCP d'écoute des connexions entrantes (réception de chats).
 *
 * Responsabilités :
 * - Ouvrir un ServerSocket sur un port donné.
 * - Accepter les connexions entrantes en boucle.
 * - Déléguer le traitement à ChatAPI (ex: ouvrir une fenêtre de chat, créer un handler, etc.).
*/
public class TCPServer {
    private final int TCP_PORT;

    /** API applicative recevant les connexions (immutable). */
    private final ChatAPI api;

    /** Socket serveur (écoute). */
    private ServerSocket serverSocket;

    /** Indique si la boucle d'écoute doit continuer. */
    private volatile boolean running;

    /**
     * Construit le serveur TCP.
     *
     * @param TCP_PORT port d'écoute
     * @param api instance de l'API qui gère les connexions entrantes
     */
    public TCPServer(int TCP_PORT, ChatAPI api) {
        this.TCP_PORT = TCP_PORT;
        this.api = api;
    }

    /**
     * Démarre l'écoute TCP et bloque sur une boucle d'acceptation.
     *
     *
     * @throws IOException si l'ouverture du ServerSocket échoue
     */
    public void startListening() throws IOException {
        serverSocket = new ServerSocket(TCP_PORT);
        running = true;

        System.out.println("TCPServer listening on port " + TCP_PORT);

        while (running) {
            try {
                Socket socketClient = serverSocket.accept(); // bloquant
                System.out.println("Incoming chat from " + socketClient.getRemoteSocketAddress());
                api.onIncomingChat(socketClient);

            } catch (SocketException e) {
                if (running) {
                    throw e;
                }
                break;
            }
        }
    }

    /**
     * Arrête l'écoute.
     *
     * Effet :
     * - Met running=false.
     * - Ferme le ServerSocket pour débloquer accept().
     *
     * @throws IOException si la fermeture échoue
     */
    public void stopListening() throws IOException {
        running = false;
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
        }
    }
}
