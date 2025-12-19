package chatsytem;

import java.io.*;
import java.net.Socket;

public class ChatHandler implements Runnable {

    private final Socket socket;

    public ChatHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try (
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            String fromLine = in.readLine();   // ex: FROM:Ons
            String msgLine  = in.readLine();   // ex: MSG:Hello

            if (fromLine == null || msgLine == null) return;

            String from = fromLine.startsWith("FROM:") ? fromLine.substring(5) : fromLine;
            String msg  = msgLine.startsWith("MSG:") ? msgLine.substring(4) : msgLine;

            // ✅ IMPORTANT : afficher sur la console du receveur (Kenza)
            System.out.println("\n[PM] " + from + " -> you: " + msg);
            System.out.print("> "); // pour remettre le prompt

            // réponse au client
            out.println("DELIVERED");

        } catch (IOException e) {
            System.err.println("ChatHandler error: " + e.getMessage());
        } finally {
            try { socket.close(); } catch (IOException ignored) {}
        }
    }

}
