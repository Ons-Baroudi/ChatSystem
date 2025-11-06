package main.resources;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.Socket;

public abstract class TCPListener implements  Listener {
    final static int port = 8532;
    private Socket userSocket;
    private BufferedReader in ;
    private PrintWriter out ;
    public void connect( InetAddress userIPaddress, int port) throws IOException {
        try {
            this.userSocket= new Socket(userIPaddress,port);
            // ouverture canal d'écriture et de lecture (même canal en même temps cad bidirectionnel)
            this.out=new PrintWriter(userSocket.getOutputStream(),true);
            this.in = new BufferedReader(new InputStreamReader(userSocket.getInputStream()));
        }catch(IOException e){
            System.out.println("receiver unknown or connection not accepted \n");
        }

    }

    public String sendLogin(String login) throws IOException{
        this.out.println(login);
        return this.in.readLine();
    }
    public void disconnect() throws IOException{
        // closing the writing canal
        this.in.close();
        // closing the reading canal
        this.out.close();
        // closing the socket
        this.userSocket.close();
    }
}
