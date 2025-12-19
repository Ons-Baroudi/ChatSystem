package chatsytem;

import java.io.*;
import java.net.Socket;

public class EchoHandler implements Runnable {
    private final Socket socket;

    public EchoHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try (
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))
        ) {
            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                if (".".equals(inputLine)) break;
                out.println(inputLine);
            }
        } catch (IOException e) {
            System.err.println("EchoHandler error: " + e.getMessage());
        } finally {
            try { socket.close(); } catch (IOException ignored) {}
        }
    }
}
