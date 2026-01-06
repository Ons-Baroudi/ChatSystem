package chatsytem;

import java.io.*;
import java.net.Socket;
import java.awt.Window ;




public class chatSender {

    public static String send(String serverIp, int serverPort, String fromLogin, String msg) throws Exception {
        try (Socket socket = new Socket(serverIp, serverPort);



             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            out.println("FROM:" + fromLogin);
            out.println("MSG:" + msg);

            return in.readLine(); // "DELIVERED"
        }
    }
}
