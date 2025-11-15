package chatsytem;

import java.io.IOException;
import java.net.*;

public class UDPListenerThread implements Runnable
{
    private final int port= 4450;
    private final int taille = 1024;
    private final boolean received=true;
    private DatagramSocket socket;

     private final String loginLocal; //c'est le login local de la machine, je l'ai ajouté au constructeur
     public UDPListenerThread(String loginLocal) throws SocketException {

         this.loginLocal=loginLocal;
         // permet à plusieurs terminaux de la même machine d'écouter sur le même port
         socket = new DatagramSocket(null);
         socket.setReuseAddress(true);
         socket.bind(new InetSocketAddress(UDPListener.port));
     }
    //on démarre le thread
    @Override
    public void run() {
        //ici on n'ouvre plus le socket puisque c'est pris en compte dans le constructeur(
        try{
            //on commence par créer un buffer qui va contenir la data à recevoir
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
                // on teste isNew avant l'ajout à la liste
                boolean isNew=!ContactList.getInstance().exists(newLogin);
                //et on l'ajoute dans la liste local
                if (isNew) {
                    ContactList.getInstance().addnewUser(new User(newLogin, senderAdr));
                }
                //si le login n'existe pas avant dans la liste des users connectés et est différent du login local on lui envoie un join pour se presenter
                if (isNew && !newLogin.equals(loginLocal)){
                    try{
                    BroadcastSender sender =new BroadcastSender();
                    System.out.println("[DEBUG] I receive join from "+ newLogin+ ", sending back JOIN for "+loginLocal);
                    // quand on reçoit une réponse de la nouvelle personne connectée on lui envoie notre identité
                    sender.sendWhoIAM(loginLocal,InetAddress.getLocalHost());}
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
                // commande reçue quand un ancien utilisateur nous envoie son identité
            case "WHOIAM":
                String existingLogin = parts[1].trim();
                // senderAdr est l'addresse reçue dans le paquet transmis
                InetAddress existingIP = senderAdr;
                if (!existingLogin.equals(loginLocal)) {
                    ContactList.getInstance().addnewUser(new User(existingLogin, existingIP));
                    System.out.println("[DEBUG] Existing user discovered: " + existingLogin);
                }
                break;
            default:
                System.out.println("Unknown message type "+ protocolType+"in "+msg );

        }
    }
}
