package chatsytem;

import javax.swing.*;
import java.net.InetAddress;
import java.net.Socket;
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

    // 3) TCP server (incoming private chats)
    TCPServer tcpServer = new TCPServer(TCP_PORT); // => adapte ton constructeur, sinon voir note plus bas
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
    System.out.println("m <login> <message>    -> send a private TCP message");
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
        }

      } else if (line.equals("s")) {
        ContactList.getInstance().showUsersLogins();

      } else if (line.equals("l")) {
        ctrl.disconnect(login);
        sender.sendLeave(login);
        running = false;

      } else if (line.startsWith("m")) {
        // format: m <login> <message>
        String[] parts = line.split(" ", 3);
        if (parts.length < 3) {
          System.out.println("Usage: m <login> <message>");
        } else {
          String target = parts[1];
          String msg = parts[2];

          InetAddress ip = ContactList.getInstance().getIp(target);
          Integer targetTCPport= ContactList.getInstance().getTCPport(target);
          if (ip == null || targetTCPport==null) {
            System.out.println("User not found: " + target);
          } else {
            try {
              Socket sock = new Socket(ip.getHostAddress(), targetTCPport);

              String finalLogin = login;
              SwingUtilities.invokeLater(() -> {
                ChatFrame frame = new ChatFrame("Client:Window", sock, finalLogin, target);
                frame.setVisible(true);
              });

            } catch (Exception e) {
              System.err.println("TCP chat failed: " + e.getMessage());
            }


          }
        }

      } else {
        System.out.println("Unknown command");
      }
    }

    System.out.println("closed session, bye");
    sca.close();
  }
}
