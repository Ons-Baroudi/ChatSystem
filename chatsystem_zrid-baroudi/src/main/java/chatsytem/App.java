package chatsytem;

import java.net.InetAddress;
import java.util.Scanner;
//Console Interface
public class App {

  public static void main(String[] args) throws Exception {

    Scanner sca=new Scanner(System.in);
    Control ctrl=new Control();
    //Preparing broadcast to send protocols JOIN, RENAME, LEAVE
    BroadcastSender sender= new BroadcastSender();
    String login;
    while(true) {
      System.out.println("Enter your chosen Login please: ");
      login=sca.nextLine().trim();
      boolean done= ctrl.create_login(login,NetworkUtils.getRealLocalIP());
      if (done) {
        break;
      }
      //System.out.println("Please try another login \n");
    }


    //Starting UDP Listening
    UDPListenerThread listener=new UDPListenerThread(login);
    Thread listenerThread = new Thread(listener);
    //used so the thread ends when main ends
    listenerThread.setDaemon(true);
    listenerThread.start();
    System.out.println("UDP listener started on port 4450");

    //join sent to announce user's existence
    sender.sendJoin(login,NetworkUtils.getRealLocalIP());
    //Declaration of usable commands
    //System.out.println("welcome "+ login+" your are now connected in our community! Congrats and have fun");
    System.out.println("\ncommandes to use in this session to simplify your life: ");
    System.out.println("r <newLogin> -> rename your login" );
    System.out.println("s            -> show connected users" );
    System.out.println("l            -> leave the chat (everyone will be notified)" );
    System.out.println("> " );

    boolean running = true;
    while (running) {
      System.out.print("> ");
      String line = sca.nextLine();
      line = line.trim();

      if (line.startsWith("r ")) {
        String newLogin = line.substring(2).trim();
        boolean updated= ctrl.update_login(login,newLogin,NetworkUtils.getRealLocalIP());
          if(updated){
            sender.sendRename(login, newLogin);
            login = newLogin;
            System.out.println("Login renamed locally to : "+ login+ "\n");}
          else {
            //System.out.println("Failed, invalid login or maybe already taken.\n");
          }

      } else if (line.equals("s")) {
        // showing local list
        ContactList.getInstance().showUsersLogins();
      } else if (line.equals("l")) {
        ctrl.disconnect(login);
        sender.sendLeave(login);
        running=false;

      } else {
        System.out.println("Unknown command");
      }
    }

    System.out.println("closed session, bye");
    sca.close();

  }}

