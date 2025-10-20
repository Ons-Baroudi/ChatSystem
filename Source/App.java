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
        // attributed an IPAddress and port to a socket
        socket = socket_handler(InetAddress.getByName("127.0.0.1"),4445);

        DatagramSocket datagramSocket = new DatagramSocket(socket.getPort());
        boolean running = true;
        byte[] buf = new byte[MAX_SIZE_BUFFER];
        // recevoir tout le temps les messages des autres
       /* while (running) {
            DatagramPacket inPacket  = new DatagramPacket(buf, buf.length);
            datagramSocket.receive(inPacket);
            String received = new String(inPacket.getData(), 0, inPacket.getLength());
            System.out.println("Received: " + received);

            if (received.equals("end")) {
                running = false;
                continue;
            }

            InetAddress senderAddress = inPacket.getAddress();
            int senderPort = inPacket.getPort();*/
        // envoyer à tout le monde : senderadress avec getadresses pour tous les user connectes de la table
            DatagramPacket outPacket = new DatagramPacket(buf, buf.length, , senderPort);
            socket.send(outPacket);
        }
        datagramsocket.close();*/
    }
}
