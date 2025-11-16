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

     public UDPListenerThread(String loginLocal) throws SocketException {
         this.loginLocal=loginLocal;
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
        String protocolType= parts[0].trim().toUpperCase();
        switch (protocolType){
            case "JOIN":
                String newLogin= parts[1].trim();
                boolean isNew=!ContactList.getInstance().exists(newLogin);
                //adding new users to the ContactList
                if (isNew) {
                    ContactList.getInstance().addnewUser(new User(newLogin, senderAdr));
                }
                // sending a broadcast of our username to the new user
                if (isNew && !newLogin.equals(loginLocal)){
                    try{
                    BroadcastSender sender =new BroadcastSender();
                    //System.out.println(" I receive join from "+ newLogin+ ", sending back JOIN for "+loginLocal);
                    sender.sendWhoIAM(loginLocal,InetAddress.getLocalHost());}
                    catch (IOException e){
                        e.printStackTrace();
                    }
                }
                break;
            case "RENAME":
                ContactList.getInstance().rename(parts[1].trim(), parts[2].trim());
                break;
            case "LEAVE":
                ContactList.getInstance().deleteUser(parts[1]);
                break;
                // used by an old user to send his login to a new user
            case "WHOIAM":
                String existingLogin = parts[1].trim();
                InetAddress existingIP = senderAdr;
                if (!existingLogin.equals(loginLocal)) {
                    ContactList.getInstance().addnewUser(new User(existingLogin, existingIP));
                    System.out.println("Existing user discovered: " + existingLogin);
                }
                break;
            default:
                System.out.println("Unknown message type "+ protocolType+"in "+msg );

        }
    }
}
