package chatsytem;

import java.net.InetAddress;
import java.util.Scanner;

public class App {

  public static void main(String[] args) throws Exception {
/*test push*/
      /*chatsytem.ContactList c1 = chatsytem.ContactList.getInstance();
      chatsytem.ContactList c2= chatsytem.ContactList.getInstance();
      System.out.println("meme instance?"+ (c1==c2));
      c1.addnewUser(new chatsytem.User("ons",InetAddress.getLocalHost()));
        c2.showUsersLogins();*/
    //interface console
    Scanner sca=new Scanner(System.in);
    Control ctrl=new Control();
    //on prepare le BC poour envoyer notre protcole JOIN, RENAME, LEAVE
    BroadcastSender sender= new BroadcastSender();
    String login;
    while(true) {
      System.out.println("Enter your chosen Login please: ");
      login=sca.nextLine().trim();
      boolean done= ctrl.create_login(login,InetAddress.getLocalHost()); //done=true, donc le login est créé avec succés sinon echcec
      if (done) {
        break;
      }
      System.out.println("Please try another login \n");
    }


    //1) on démarre l'coute udp
    UDPListenerThread listener=new UDPListenerThread(login);
    Thread listenerThread = new Thread(listener);
    listenerThread.setDaemon(true); //comme ça le thread se termine quand le maintermine
    listenerThread.start();
    System.out.println("UDP listenr started on port 4450");



    //on envoie un join pour annoncer la presence
    sender.sendJoin(login,InetAddress.getLocalHost());
   // ContactList.getInstance().addnewUser(new User(login, InetAddress.getLocalHost()));
    System.out.println("welcome "+ login+" your are now connected in our community! Congrats and have fun");
    System.out.println("\ncommandes to use in this session to simplify your life: ");
    System.out.println("r <newLogin> -> rename your login" );
    System.out.println("s            -> show connected users" );
    System.out.println("l            -> leave the chat (everyone will be notified)" );
    System.out.println("q            -> quit without BC" );
    System.out.println("> " );
    //icic, on decalre les commandes qu'on va utiliser lors de la sessions

    boolean running = true;
    while (running) {
      System.out.print("> ");
      String line = sca.nextLine();
      line = line.trim();

      if (line.startsWith("r ")) {
        String newLogin = line.substring(2).trim();
        boolean updated= ctrl.update_login(login,newLogin,InetAddress.getLocalHost());
          if(updated){
            //si succés (update = true) on rename
            sender.sendRename(login, newLogin);
            login = newLogin;
            System.out.println("Login renamed locally to : "+ login+ "\n");}
          else {
            System.out.println("Failed, invalid login or maybe already taken.\n");
          }

      } else if (line.equals("s")) {
        // afficher la liste locale
        ContactList.getInstance().showUsersLogins();
      } else if (line.equals("l")) {
        ctrl.disconnect(login);
        sender.sendLeave(login);
        //ContactList.getInstance().deleteUser(login);
        running=false;
      } else if (line.equals("q")) {
        running = false;//sans BC
      } else {
        System.out.println("Unknown command");
      }
    }

    System.out.println("closed session, bye");
    sca.close();

  }}

