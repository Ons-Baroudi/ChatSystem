package Source;
import com.sun.tools.jconsole.JConsoleContext;

import java.net.*;
public class User {
    // variables
    private String login;
    private InetAddress userIPaddress;
    private enum Connectionstate { CONNECTED, DISCONNECTED};
    private Connectionstate userstate;

    // Constructeur
    private User(String login,InetAddress userIPaddress){
        this.login=login ;
        this.userIPaddress=userIPaddress;
        this.userstate=Connectionstate.DISCONNECTED;

    }

    public String getLogin() {
        return login;
    }
    public InetAddress getUserIPaddress() {
        return userIPaddress;
    }

    public boolean isConnected() {
        return userstate == Connectionstate.CONNECTED;
    }

    public void connect() {
        userstate = Connectionstate.CONNECTED;
    }

    public void disconnect() {
        userstate = Connectionstate.DISCONNECTED;
    }
}
