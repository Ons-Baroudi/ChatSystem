package chatsytem;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.Socket;

public class ClientHandler implements Runnable {

    private final Socket socket;

    ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try (
                BufferedReader in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(
                        socket.getOutputStream(), true)
        ) {
            // 1) Le client envoie son login
            String login = in.readLine();
            if (login == null) {
                return; // client fermé sans rien dire
            }

            InetAddress ip = socket.getInetAddress();
            ContactList contacts = ContactList.getInstance();

            // 2) Tentative d'enregistrement du login
            Control crt=new Control();

            boolean ok = crt.create_login(login,NetworkUtils.getRealLocalIP());

            if (ok) {
                out.println("OK"); // login accepté
                System.out.println("User " + login + " registered from " + ip);
            } else {
                out.println("LOGIN_ALREADY_UabstractSED");
                System.out.println("Refused login '" + login + "' from " + ip);
            }

            // Ici, soit tu fermes la connexion,
            // soit tu continues à lire d'autres messages si besoin.

        } catch (IOException e) {
            System.err.println("Error with client: " + e.getMessage());
        } finally {
            try {
                socket.close();
            } catch (IOException ignored) {}
        }
    }
}

