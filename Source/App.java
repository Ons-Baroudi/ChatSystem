package Source;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.Socket;

public class App  {
    private static final int MAX_SIZE_BUFFER= 256 ;
    private static Socket socket;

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
   User user1 = new User("ons", InetAddress.getByName("127.0.0.0"));
   User user2 = new User("on", InetAddress.getByName("127.0.0.15"));
   User user3 = new User("onsBaroudiKenzaZridiOnsYosr", InetAddress.getByName("127.0.0.12"));
   User user4 =  new User("nosnos", InetAddress.getByName("127.0.0.19"));
   User user5 = new User("nosnos",InetAddress.getByName("127.0.0.16"));

   Control control= new Control();
   System.out.println("------------------User 1-------------------------");
   control.is_valid(user1.getLogin());
   System.out.println("------------------User 2-------------------------");
   control.is_valid(user2.getLogin());
   System.out.println("------------------User 3-------------------------");
   control.is_valid(user3.getLogin());
   System.out.println("------------------User 4-------------------------");
   control.is_valid(user4.getLogin());
   contactl.addnewUser(user4);
   System.out.println("------------------User 5-------------------------");
   control.is_valid(user5.getLogin());
    }


}

