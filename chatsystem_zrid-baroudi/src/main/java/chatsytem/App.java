package chatsytem;

import java.net.InetAddress;
import java.util.Scanner;

public class App {

    public static void main(String[] args) throws Exception {

      /*chatsytem.ContactList c1 = chatsytem.ContactList.getInstance();
      chatsytem.ContactList c2= chatsytem.ContactList.getInstance();
      System.out.println("meme instance?"+ (c1==c2));
      c1.addnewUser(new chatsytem.User("ons",InetAddress.getLocalHost()));
        c2.showUsersLogins();*/
      //1) on démarre l'coute udp
      UDPListenerThread listener=new UDPListenerThread();
      Thread listenerThread = new Thread(listener);
      listenerThread.start();
      System.out.println("UDP listenr started on port 4446");

      //on prepare le BC poour envoyer notre protcole JOIN, RENAME, LEAVE
      BroadcastSender sender= new BroadcastSender();

      //interface console
      Scanner sca=new Scanner(System.in);
      System.out.println("Enter your chosen LOgin please: ");
      String login= sca.nextLine();

      //on envoie un join pour annoncer la presence
      sender.sendJoin(login,InetAddress.getLocalHost());
      ContactList.getInstance().addnewUser(new User(login, InetAddress.getLocalHost()));
      System.out.println("welcome "+ login+" your are now connected in our community! Congrats and have fun");

      //icic, on decalre les commandes qu'on va utiliser lors de la sessions
      boolean connected = true;
      while(connected){
        System.out.println("\ncommandes to use in this session to simplify your life: ");
        System.out.println("r <newLogin> -> rename your login" );
        System.out.println("s            -> show connected users" );
        System.out.println("l            -> leave the chat (everyone will be notified)" );
        System.out.println("q            -> quit without BC" );
        System.out.println("> " );

        String input= sca.nextLine().trim()    ;

        if(input.startsWith("r ")){
          String newLogin=input.substring(2).trim();
          sender.sendRename(login,newLogin);
          ContactList.getInstance().rename(login,newLogin);
          login = newLogin;
          System.out.println("Renamed successfully tp"+ login);
        } else if (input.equals("s ")) {
          ContactList.getInstance().showUsersLogins();
        } else if (input.equals("l")) {
          sender.sendLeave(login);
          ContactList.getInstance().deleteUser(login);
          System.out.println("CIAO" +login);
        } else if (input.equals("q ")) {
          connected=false;

        }else {System.out.println("Unknown command");}

      }
      System.out.println("closed session, bye");
      sca.close();

}}



