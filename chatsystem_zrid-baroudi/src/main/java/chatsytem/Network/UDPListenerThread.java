package chatsytem.Network;

import chatsytem.Model.User;
import chatsytem.Service.ContactList;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;

/**
 * Thread d'écoute UDP (Runnable) qui reçoit et traite les messages de découverte/présence.
 *
 * Corrections appliquées :
 * - Remplacement de "final boolean received=true" par "volatile boolean running"
 *   + méthode stop() pour arrêter proprement.
 * - Encodage UTF-8 explicite.
 * - Une seule source de vérité pour le port : UDPListener.PORT.
 * - Gestion du cas attendu : socket.close() déclenche une SocketException dans receive().
 */
public class UDPListenerThread implements Runnable {

    /** Taille max du datagramme reçu (octets). */
    private static final int BUFFER_SIZE = 1024;

    /** Socket UDP bindée sur le port d'écoute. */
    private final DatagramSocket socket;

    /** Login de la machine locale. */
    private final String loginLocal;

    /** Port TCP local pour accepter les connexions de chat. */
    private final int tcpPortLocal;

    /** Flag d'exécution (arrêtable depuis un autre thread). */
    private volatile boolean running = true;

    /**
     * Construit le listener UDP et bind sur UDPListener.PORT.
     *
     * @param loginLocal login local
     * @param tcpPortLocal port TCP local
     * @throws SocketException si création/bind échoue
     */
    public UDPListenerThread(String loginLocal, int tcpPortLocal) throws SocketException {
        this.loginLocal = loginLocal;
        this.tcpPortLocal = tcpPortLocal;

        // Création manuelle pour configurer reuseAddress avant bind
        this.socket = new DatagramSocket(null);
        this.socket.setReuseAddress(true);

        // Bind sur le port commun
        this.socket.bind(new InetSocketAddress(UDPListener.PORT));
    }

    /**
     * Boucle principale : reçoit un datagramme, le convertit en String, puis le traite.
     * Méthode bloquante, à exécuter dans un thread dédié.
     */
    @Override
    public void run() {
        byte[] buffer = new byte[BUFFER_SIZE];

        while (running) {
            try {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);

                String msgReceived = new String(
                        packet.getData(),
                        0,
                        packet.getLength(),
                        StandardCharsets.UTF_8
                );

                handleMessage(msgReceived, packet.getAddress());

            } catch (SocketException e) {
                // Attendu quand stop() ferme le socket
                if (running) {
                    e.printStackTrace();
                }
                break;

            } catch (IOException e) {
                e.printStackTrace();
            } catch (RuntimeException e) {
                // Protection contre messages malformés
                e.printStackTrace();
            }
        }
    }

    /**
     * Arrête le listener :
     * - running=false pour arrêter la boucle
     * - socket.close() pour débloquer receive()
     */
    public void stop() {
        running = false;
        socket.close();
    }

    /**
     * Traite un message UDP entrant.
     *
     * Format attendu (séparateur ';') :
     * - JOIN;login;...;tcpPort
     * - RENAME;oldLogin;newLogin
     * - LEAVE;login
     * - WHOIAM;login;...;tcpPort
     * - LOGINCONFLICT;login;ip
     */
    private void handleMessage(String msg, InetAddress senderAdr) throws IOException {
        String[] parts = msg.split(";");
        if (parts.length == 0) return;

        String protocolType = parts[0]
                .replace("\n", "")
                .replace("\r", "")
                .trim()
                .toUpperCase();

        switch (protocolType) {

            // ----------------------------
            // JOIN
            // ----------------------------
            case "JOIN": {
                if (parts.length < 4) {
                    System.out.println("[DEBUG] Malformed JOIN: " + msg);
                    break;
                }

                String newLogin = parts[1].trim();
                InetAddress newIP = senderAdr;
                InetAddress myIP = NetworkUtils.getRealLocalIP();
                int tcpPort = Integer.parseInt(parts[3].trim());

                boolean isEchoFromMe =
                        newLogin.equals(loginLocal) &&
                                newIP.getHostAddress().equals(myIP.getHostAddress());

                if (isEchoFromMe) {
                    if (!ContactList.getInstance().exists(newLogin)) {
                        ContactList.getInstance().addnewUser(new User(newLogin, newIP, tcpPort));
                    }
                    break;
                }

                boolean alreadyExists = ContactList.getInstance().exists(newLogin);

                if (alreadyExists) {
                    try {
                        BroadcastSender sender = new BroadcastSender();
                        sender.sendLoginConflict(newLogin, newIP);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                } else {
                    ContactList.getInstance().addnewUser(new User(newLogin, newIP, tcpPort));

                    try {
                        BroadcastSender sender = new BroadcastSender();
                        sender.sendWhoIAM(loginLocal, myIP, tcpPortLocal);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
                break;
            }

            // ----------------------------
            // RENAME
            // ----------------------------
            case "RENAME": {
                if (parts.length < 3) {
                    System.out.println("[DEBUG] Malformed RENAME: " + msg);
                    break;
                }
                ContactList.getInstance().rename(parts[1].trim(), parts[2].trim());
                break;
            }

            // ----------------------------
            // LEAVE
            // ----------------------------
            case "LEAVE": {
                if (parts.length < 2) {
                    System.out.println("[DEBUG] Malformed LEAVE: " + msg);
                    break;
                }
                ContactList.getInstance().deleteUser(parts[1].trim());
                break;
            }

            // ----------------------------
            // WHOIAM
            // ----------------------------
            case "WHOIAM": {
                if (parts.length < 4) {
                    System.out.println("[DEBUG] Malformed WHOIAM: " + msg);
                    break;
                }

                String existingLogin = parts[1].trim();
                InetAddress existingIP = senderAdr;
                int existingTCPPort = Integer.parseInt(parts[3].trim());

                if (!existingLogin.equals(loginLocal)) {
                    ContactList.getInstance().addnewUser(new User(existingLogin, existingIP, existingTCPPort));
                    System.out.println("Existing user discovered: " + existingLogin);
                }
                break;
            }

            // ----------------------------
            // LOGINCONFLICT
            // ----------------------------
            case "LOGINCONFLICT": {
                if (parts.length < 3) {
                    System.out.println("[DEBUG] Malformed LOGINCONFLICT: " + msg);
                    break;
                }

                String conflictedLogin = parts[1].trim();
                String conflictedIP = parts[2].trim();

                String myIP = NetworkUtils.getRealLocalIP().getHostAddress();

                if (loginLocal.equals(conflictedLogin) && myIP.equals(conflictedIP)) {
                    System.out.println(
                            "\n[WARNING] Your login '" + loginLocal + "' is already used by another user on the network.\n" +
                                    "The application will now exit. Please restart with a different login.\n"
                    );
                    System.exit(1);
                }
                break;
            }

            default:
                // Commande inconnue -> ignore
                break;
        }
    }
}
