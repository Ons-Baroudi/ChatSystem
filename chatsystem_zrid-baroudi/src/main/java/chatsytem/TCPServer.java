package chatsytem;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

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
            ChatFrame frame = new ChatFrame("Server:Window", socketClient, "Kenza", "Ons");
            frame.setVisible(true);
        }
    }

    public void stopListening() throws IOException {
        running = false;
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
        }
    }
}
