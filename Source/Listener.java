package Source;

import java.io.IOException;
import java.net.*;
public interface Listener {

        // connection
        public void connect(String login, InetAddress userIPaddress) throws IOException;
        public void disconnect(String login,InetAddress userIPaddress) throws IOException;
}
