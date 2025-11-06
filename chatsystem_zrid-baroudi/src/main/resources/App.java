package main.resources;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.Socket;
/*
public class App  {



   private static final int MAX_SIZE_BUFFER= 256 ;
    static Socket socket;

    private static Socket socket_handler ( InetAddress IPaddress,int port){
        Socket socket1;
        try {
            socket1 = new Socket(IPaddress,port);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return socket1;
    }
    public static void main(String[] args) throws IOException {
        ContactList contactl = new ContactList();
        Control control= new Control();
        InetAddress ip = InetAddress.getLocalHost();
   User user1 = new User("ons", ip);
   User user2 = new User("kizou", ip);
   contactl.addnewUser(user1);
   contactl.addnewUser(user2);


   contactl.showUsersLogins();

   control.update_login("ons","nosnos",ip);

   control.disconnect("kizou");

   contactl.showUsersLogins();



}*/
import java.net.InetAddress;

public class App {
    public static void main(String[] args) throws Exception {

        // 0) on prépare les objets dont on a besoin
        ContactList contactList= new ContactList();
        Control control = new Control();
        InetAddress myIp = InetAddress.getLocalHost();

        // 1) (optionnel) on démarre l’écoute UDP dans un thread
        // seulement si tu as une classe UDPListenerThread qui fait un receive en boucle
        // sinon tu commentes ces 3 lignes
        UDPListenerThread udpThread = new UDPListenerThread();
        new Thread(udpThread).start();
        System.out.println(">>> UDP listener started\n");

        // 2) TEST CREATION
        System.out.println("=== TEST 1 : création de logins ===");
        control.create_login("ons", myIp);          // doit passer
        control.create_login("kenza", myIp);        // doit passer
        control.create_login("ons", myIp);          // doit REFUSER (déjà pris)
        contactList.showUsersLogins();                  // tu devrais voir ons, kenza
        System.out.println();

        // 3) TEST RENAME OK
        System.out.println("=== TEST 2 : rename qui marche ===");
        control.update_login("ons", "baroudi", myIp);   // ons -> baroudi
        contactList.showUsersLogins();                      // doit montrer baroudi, kenza
        System.out.println();

        // 4) TEST RENAME KO (nouveau login déjà pris)
        System.out.println("=== TEST 3 : rename qui échoue (login déjà pris) ===");
        control.update_login("baroudi", "kenza", myIp);  // doit échouer
        contactList.showUsersLogins();                       // doit rester baroudi, kenza
        System.out.println();

        // 5) TEST DECONNEXION
        System.out.println("=== TEST 4 : déconnexion ===");
        control.disconnect("kenza");                     // on enlève kenza
        contactList.showUsersLogins();                       // doit rester baroudi
        System.out.println();

        // 6) TEST DECONNEXION D’UN LOGIN INCONNU
        System.out.println("=== TEST 5 : déconnexion d’un inconnu ===");
        control.disconnect("toto");                      // doit juste dire que ça n’existe pas
        contactList.showUsersLogins();
        System.out.println();

        // 7) TEST UDP / BROADCAST (si tu as une classe BroadcastSender)
        System.out.println("=== TEST 6 : envoi d’un message UDP ===");
        BroadcastSender sender = new BroadcastSender();
        sender.sendMessage("HELLO;baroudi");             // ton listener doit l’afficher
        System.out.println("Message UDP envoyé.");
    }
}


