package chatsytem;

import java.net.InetAddress;
import java.util.Scanner;

public class App {

  // Ports cohérents
  private static final int UDP_PORT = 4450;
  //private static final int TCP_PORT = 5000;
  public static void main(String[] args) throws Exception {

    int TCP_PORT= 5002;
    if(args.length >= 1) {
      try {
        TCP_PORT= Integer.parseInt(args[0]);
      } catch (NumberFormatException e) {
        System.out.println("Invalid TCP port . using default 5002");
      }
    }


    Scanner sca = new Scanner(System.in);
    Control ctrl = new Control();
    BroadcastSender sender = new BroadcastSender();

    String login;

    // 1) Choix login local
    while (true) {
      System.out.println("Enter your chosen Login please: ");
      login = sca.nextLine().trim();
      boolean done = ctrl.create_login(login, NetworkUtils.getRealLocalIP());
      if (done) break;
    }

    // 2) UDP listener
    UDPListenerThread listener = new UDPListenerThread(login,TCP_PORT);
    Thread listenerThread = new Thread(listener);
    listenerThread.setDaemon(true);
    listenerThread.start();
    System.out.println("UDP listener started on port " + UDP_PORT);

    ChatAPI chatApi = new ChatAPI(login);
    // serveur TCP
    TCPServer tcpServer = new TCPServer(TCP_PORT, chatApi); // => adapte ton constructeur, sinon voir note plus bas
    Thread tcpThread = new Thread(() -> {
      try {
        tcpServer.startListening();
      } catch (Exception e) {
        System.err.println("TCP server stopped: " + e.getMessage());
      }
    });
    tcpThread.setDaemon(true);
    tcpThread.start();
    System.out.println("TCP server started (incoming chats) on port " + TCP_PORT);

    // 4) Broadcast JOIN
    sender.sendJoin(login, NetworkUtils.getRealLocalIP(),TCP_PORT);

    // 5) Help commands
    System.out.println("\ncommandes to use in this session:");
    System.out.println("r <newLogin>           -> rename your login");
    System.out.println("s                      -> show connected users");
    System.out.println("m <login>              -> open a private TCP chat window");
    System.out.println("l                      -> leave the chat (everyone will be notified)");
    //System.out.println("h                     -> meme en cas de deconnexion voir historique");
    
    boolean running = true;
    while (running) {
      System.out.print("> ");
      String line = sca.nextLine().trim();

      if (line.startsWith("r ")) {
        String newLogin = line.substring(2).trim();

        boolean updated = ctrl.update_login(login, newLogin, NetworkUtils.getRealLocalIP());
        if (updated) {
          sender.sendRename(login, newLogin);
          login = newLogin;
          System.out.println("Login renamed locally to: " + login);
        }

      } else if (line.equals("s")) {
        ContactList.getInstance().showUsersLogins();

      } else if (line.equals("l")) {
        ctrl.disconnect(login);
        sender.sendLeave(login);
        running = false;

      }else if (line.startsWith("m")) {
        String[] parts = line.split(" ", 2);
        if (parts.length < 2) {
          System.out.println("Usage: m <login>");
          continue;
        }
        String target = parts[1].trim();

        try {
          chatApi.openChatWith(target);
        } catch (Exception e) {
          System.err.println("Open chat failed: " + e.getMessage());
        }
      }
      else {
        System.out.println("Unknown command");
      }
    }

    System.out.println("closed session, bye");
    sca.close();
  }
}
/*
public class App {

  private static final int UDP_PORT = 4450;

  public static void main(String[] args) throws Exception {

    int TCP_PORT = 5002;
    if (args.length >= 1) {
      try {
        TCP_PORT = Integer.parseInt(args[0]);
      } catch (NumberFormatException e) {
        System.out.println("Invalid TCP port . using default 5002");
      }
    }

    Scanner sca = new Scanner(System.in);
    Control ctrl = new Control();
    BroadcastSender sender = new BroadcastSender();

    String login;

    // 1) Choix login local
    while (true) {
      System.out.println("Enter your chosen Login please: ");
      login = sca.nextLine().trim();
      boolean done = ctrl.create_login(login, NetworkUtils.getRealLocalIP());
      if (done) break;
    }

    // 2) UDP listener
    UDPListenerThread listener = new UDPListenerThread(login, TCP_PORT);
    Thread listenerThread = new Thread(listener);
    listenerThread.setDaemon(true);
    listenerThread.start();
    System.out.println("UDP listener started on port " + UDP_PORT);

    // 3) TCP server (incoming private chats)  ✅ now receives my login
    TCPServer tcpServer = new TCPServer(TCP_PORT, login);
    Thread tcpThread = new Thread(() -> {
      try {
        tcpServer.startListening();
      } catch (Exception e) {
        System.err.println("TCP server stopped: " + e.getMessage());
      }
    });
    tcpThread.setDaemon(true);
    tcpThread.start();
    System.out.println("TCP server started (incoming chats) on port " + TCP_PORT);

    // 4) Broadcast JOIN
    sender.sendJoin(login, NetworkUtils.getRealLocalIP(), TCP_PORT);

    // 5) Help commands
    System.out.println("\ncommandes to use in this session:");
    System.out.println("r <newLogin>           -> rename your login");
    System.out.println("s                      -> show connected users");
    System.out.println("m <login>              -> open a private TCP chat window");
    System.out.println("l                      -> leave the chat (everyone will be notified)");

    boolean running = true;
    while (running) {
      System.out.print("> ");
      String line = sca.nextLine().trim();

      if (line.startsWith("r ")) {
        String newLogin = line.substring(2).trim();

        boolean updated = ctrl.update_login(login, newLogin, NetworkUtils.getRealLocalIP());
        if (updated) {
          sender.sendRename(login, newLogin);
          login = newLogin;
          System.out.println("Login renamed locally to: " + login);
          // (optionnel) tu peux aussi informer TCPServer si tu veux gérer rename côté serveur
        }

      } else if (line.equals("s")) {
        ContactList.getInstance().showUsersLogins();

      } else if (line.equals("l")) {
        ctrl.disconnect(login);
        sender.sendLeave(login);
        running = false;

      } else if (line.startsWith("m")) {
        // format: m <login>
        String[] parts = line.split(" ", 2);
        if (parts.length < 2) {
          System.out.println("Usage: m <login>");
          continue;
        }

        String target = parts[1].trim();
        InetAddress ip = ContactList.getInstance().getIp(target);
        Integer targetTCPport = ContactList.getInstance().getTCPport(target);

        if (ip == null || targetTCPport == null) {
          System.out.println("User not found: " + target);
          continue;
        }

        try {
          Socket sock = new Socket(ip.getHostAddress(), targetTCPport);
          String meNow = login;

          SwingUtilities.invokeLater(() -> {
            // otherLogin affiché au début = target (mais sera confirmé dynamiquement via HELLO)
            ChatFrame frame = new ChatFrame("Chat: " + meNow + " -> " + target, sock, meNow, target);
            frame.setVisible(true);
          });

        } catch (Exception e) {
          System.err.println("TCP chat failed: " + e.getMessage());
        }

      } else {
        System.out.println("Unknown command");
      }
    }

    System.out.println("closed session, bye");
    sca.close();
  }
}
*/