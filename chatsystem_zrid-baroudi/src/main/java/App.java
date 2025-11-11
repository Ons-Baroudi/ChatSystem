package  main;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.Socket;
import  java.util.Scanner;
public class App {
    public static void main(String[] args) throws Exception {
//on commence l'ecoute
        new Thread(new UDPListenerThread()).start();
        //on recupère le pseudo au clavier
        Scanner s= new Scanner(System.in) ;
        System.out.println("Enter your login: ");
        String login= s.nextLine();

        //créer coté local
        Control c= new Control();
        InetAddress myIp= InetAddress.getLocalHost();
        c.create_login(login,myIp);

        //bc join
        BroadcastSender send= new BroadcastSender();
        send.sendJoin(login, myIp);

        c.getContactList().showUsersLogins();



    }
}


