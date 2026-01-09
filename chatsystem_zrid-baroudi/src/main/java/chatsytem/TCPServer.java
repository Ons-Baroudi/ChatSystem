package chatsytem;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class TCPServer {

    private final int TCP_PORT;
    private final ChatAPI api;

    private ServerSocket serverSocket;
    private volatile boolean running;

    public TCPServer(int TCP_PORT, ChatAPI api) {
        this.TCP_PORT = TCP_PORT;
        this.api = api;
    }

    public void startListening() throws IOException {
        serverSocket = new ServerSocket(TCP_PORT);
        running = true;

        System.out.println("TCPServer listening on port " + TCP_PORT);

        while (running) {
            Socket socketClient = serverSocket.accept();
            System.out.println("Incoming chat from " + socketClient.getRemoteSocketAddress());

            // délègue à l'API (qui lance la fenêtre)
            api.onIncomingChat(socketClient);
        }
    }

    public void stopListening() throws IOException {
        running = false;
        if (serverSocket != null && !serverSocket.isClosed()) serverSocket.close();
    }
}




/*
public class TCPServer{

    private final int TCP_PORT;


    private ServerSocket serverSocket;
    private volatile boolean running;
    public TCPServer(int TCP_PORT){
        this.TCP_PORT=TCP_PORT;
    }

    public void startListening() throws IOException {
        serverSocket = new ServerSocket(TCP_PORT);
        running = true;

        System.out.println("EchoServer Listening on port " + TCP_PORT);

        while (running) {
            Socket socketClient = serverSocket.accept();
            System.out.println("New client from " + socketClient.getRemoteSocketAddress());

            Thread t = new Thread(new ChatHandler(socketClient));
            t.start();
        }
    }

    public void stopListening() throws IOException {
        running = false;
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
        }
    }
}
*/
