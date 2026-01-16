// not used yet but will be once we refactor UDPListener and TCPListener
package chatsytem.Network;

import java.io.IOException;
import java.net.*;
public interface Listener {

    // connection
    public void connect(String login, InetAddress userIPaddress) throws IOException;
    public void disconnect(String login,InetAddress userIPaddress) throws IOException;
}
