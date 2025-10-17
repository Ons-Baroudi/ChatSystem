package Source;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.Socket;

public abstract class UDPListener implements  Listener {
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
             System.out.println("receiver unknown");
        }

    }
    public void disconnect(String login,InetAddress userIPaddress) {
    }
}
