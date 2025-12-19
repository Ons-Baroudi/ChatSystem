package chatsytem;

import java.io.IOException;
import java.net.*;

public class UDPListenerThread implements Runnable
{
    private final int port= 4450;
    private final int taille = 1024;
    private final boolean received=true;
    private DatagramSocket socket;
// local login of the machine receiving the commands
     private final String loginLocal;
    private final int tcpPortLocal;
     public UDPListenerThread(String loginLocal, int tcpPortLocal) throws SocketException {
         this.loginLocal=loginLocal;
         this.tcpPortLocal=tcpPortLocal;
         socket = new DatagramSocket(null);
         // optional but helpful for testing :two terminals can listen on the same port
         socket.setReuseAddress(true);
         socket.bind(new InetSocketAddress(UDPListener.port));
     }

    //starting thread
    @Override
    public void run() {
        try{
            //buffer that will contain received data
            byte[] buffer= new byte[taille];

            while(received){
                //empty udp packet prepared
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                // data reception and conversion
                socket.receive(packet);
                String msgReceived= new String(packet.getData(),0, packet.getLength());
                handleMessage(msgReceived, packet.getAddress());
            }


        }
        catch (IOException e) {
            e.printStackTrace();
        }

    }

    //received message treatment
    private  void handleMessage(String msg, InetAddress senderAdr) throws IOException {
//parsing received message using ";" separator
        String[] parts= msg.split(";");
        //retrieving protocol type and treating the different cases
        String protocolType= parts[0].replace("\n", "")
                .replace("\r", "")
                .trim()
                .toUpperCase();

        switch (protocolType){
            // ----------------------------------------------------
            // 1) JOIN
            // ----------------------------------------------------
            case "JOIN": {
                if (parts.length < 4) {
                    System.out.println("[DEBUG] Malformed JOIN: " + msg);
                    break;
                }

                String newLogin = parts[1].trim();
                InetAddress newIP = senderAdr;                  // IP de celui qui a envoyé le JOIN
                InetAddress myIP = NetworkUtils.getRealLocalIP();  // IP locale
                int tcpPORT= Integer.parseInt(parts[3].trim());

                // Est-ce que c'est mon propre broadcast qui revient ?
                boolean isEchoFromMe =
                        newLogin.equals(loginLocal) &&
                                newIP.getHostAddress().equals(myIP.getHostAddress());

                if (isEchoFromMe) {
                    // Au pire, on s'assure que je suis dans la liste locale
                    if (!ContactList.getInstance().exists(newLogin)) {
                        ContactList.getInstance().addnewUser(new User(newLogin, newIP,tcpPORT));
                    }
                    break;
                }

                boolean alreadyExists = ContactList.getInstance().exists(newLogin);

                if (alreadyExists) {
                    // Sur MA machine, ce login est déjà utilisé.
                    // -> conflit pour celui qui vient d'envoyer JOIN (newLogin, newIP)
                    try {
                        BroadcastSender sender = new BroadcastSender();
                        sender.sendLoginConflict(newLogin, newIP);
                       // System.out.println("[DEBUG] LOGINCONFLICT sent for login " +
                             //   newLogin + " and IP " + newIP.getHostAddress());
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                } else {
                    // Nouveau pseudo jamais vu : je l'ajoute
                    ContactList.getInstance().addnewUser(new User(newLogin, newIP,tcpPORT));

                    // et je me présente
                    try {
                        BroadcastSender sender = new BroadcastSender();
                        sender.sendWhoIAM(loginLocal, myIP,tcpPortLocal);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
                break;
            }


            case "RENAME":
                ContactList.getInstance().rename(parts[1].trim(), parts[2].trim());
                break;
            case "LEAVE":
                ContactList.getInstance().deleteUser(parts[1]);
                break;
                // used by an old user to send his login to a new user
            case "WHOIAM":
                if (parts.length <4) {
                    System.out.println("DEBUG: malformed whoiam "+ msg);
                    break;
                }
                String existingLogin = parts[1].trim();
                InetAddress existingIP = senderAdr;
               // int existingTCPport= Integer.parseInt(parts[3].trim());
                int existingTCPPort=Integer.parseInt(parts[3].trim());
                if (!existingLogin.equals(loginLocal)) {
                    ContactList.getInstance().addnewUser(new User(existingLogin, existingIP, existingTCPPort));
                    System.out.println("Existing user discovered: " + existingLogin);
                }
                break;
            // ----------------------------------------------------
            // 3) LOGINCONFLICT : le login/ IP en conflit doivent quitter
            // ----------------------------------------------------
            case "LOGINCONFLICT": {
                if (parts.length < 3) {
                   // System.out.println("Malformed LOGINCONFLICT: " + msg);
                    break;
                }

                String conflictedLogin = parts[1].trim();
                String conflictedIP = parts[2].trim();

                String myIP = NetworkUtils.getRealLocalIP().getHostAddress();

                // *** C'est MOI qui suis en conflit ? ***
                if (loginLocal.equals(conflictedLogin) &&
                       (myIP.equals(conflictedIP))) {

                    // Forcer le "leave" : on kill tout le process
                    System.out.println(
                            "\n[WARNING] Your login '" + loginLocal + "' is already used by another user on the network.\n" +
                                    "The application will now exit. Please restart with a different login.\n"
                    );
                    System.exit(1);
                }
                // sinon : le conflit concerne quelqu’un d’autre -> on ignore
                break;
            }




        }}
    }

