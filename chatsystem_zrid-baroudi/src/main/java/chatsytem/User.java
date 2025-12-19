package chatsytem;

import java.net.*;
public class User {

    private String login;
    private InetAddress userIPaddress;

    public Integer getTCPport() {
        return tcpPort;
    }

    private enum Connectionstate { CONNECTED, DISCONNECTED};
    private Connectionstate userstate;
    private  int tcpPort ;

   public User(String login, InetAddress userIPaddress){
        this.login=login ;
        this.userIPaddress=userIPaddress;
        this.userstate=Connectionstate.DISCONNECTED;

    }
    public User(String login, InetAddress userIPaddress, int tcpPort){
        this.login=login ;
        this.userIPaddress=userIPaddress;
        this.userstate=Connectionstate.DISCONNECTED;
        this.tcpPort = tcpPort;

    }

    public String getLogin() {
        return login;
    }

    public InetAddress getUserIPaddress() {
        return userIPaddress;
    }


     //FUNCTIONS TO USE FOR THE TCP part

    /*public boolean isConnected() {
        return userstate == Connectionstate.CONNECTED;
    }

    public void connect() {
        userstate = Connectionstate.CONNECTED;
    }

    public void disconnect() {
        userstate = Connectionstate.DISCONNECTED;
    }*/

}
