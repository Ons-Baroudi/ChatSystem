package Source;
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

}
