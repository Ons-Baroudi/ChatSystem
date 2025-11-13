package chatsytem;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.UnknownHostException;

public class UDPListenerThread implements Runnable
{
    private final int port= 4450;
    private final int taille = 1024;
    private final boolean received=true;
     private final String loginLocal; //c'est le login local de la machine, je l'ai ajouté au constructeur
     public UDPListenerThread(String loginLocal) {
         this.loginLocal=loginLocal;
     }
    //on démarre le thread
    @Override
    public void run() {
        //icic on ouvre un socket udp sur le port 4446
        try(DatagramSocket socket= new DatagramSocket(port)){
            //on commence par créer un bufefr qui va contenir la data à recevoir
            byte[] buffer= new byte[taille];

            while(received){
                //on prépare un packet udp vuide
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);

                //on attend la reception  puis on le convertit sous forme lisible
                socket.receive(packet);
                String msgReceived= new String(packet.getData(),0, packet.getLength());
                //on traite le message
                handleMessage(msgReceived, packet.getAddress());
            }


        }
        catch (IOException e) {
            e.printStackTrace();
        }

    }

    //traitement de message recu
    private  void handleMessage(String msg, InetAddress senderAdr) throws IOException {
//on decoupe le msg recu
        String[] parts= msg.split(";");
        //o fait on a fait des message du genre JOIN ; Ons et le plit va nous permettre de ditinguer le login de l'étape du protocole
        String protocolType= parts[0].trim().toUpperCase(); //soit le type de procyocl JOIN, LEAVE ou  REname
        switch (protocolType){
            case "JOIN":
                String newLogin= parts[1].trim();
                //et on l'ajoute dans la liste local
                ContactList.getInstance().addnewUser(new User(newLogin, senderAdr));
                boolean isNew=!ContactList.getInstance().exists(newLogin);
                //si le login n'existe pas avant dans la liste des users connectés on lui envoie un join pour se presenter
                if (isNew && !newLogin.equals(loginLocal)){
                    try{
                    BroadcastSender sender =new BroadcastSender();
                    System.out.println("[DEBUG] I receive join from "+ newLogin+ ", sending back JOIN for "+loginLocal);
                    sender.sendJoin(newLogin,InetAddress.getLocalHost());}
                    catch (IOException e){
                        e.printStackTrace();
                    }
                }
                break;
            case "RENAME":
                ContactList.getInstance().rename(parts[1].trim(), parts[2].trim()); //oldlogin et newlogin
                break;
            case "LEAVE":
                ContactList.getInstance().deleteUser(parts[1]);//on delete son login
                break;
            default:
                System.out.println("Unknown message type "+ protocolType+"in "+msg );

        }
    }
}
