package chatsytem;

import java.net.*;
import java.util.*;

public class NetworkUtils {

    public static InetAddress getRealLocalIP() throws SocketException {
        Enumeration<NetworkInterface> nets = NetworkInterface.getNetworkInterfaces();

        while (nets.hasMoreElements()) {
            NetworkInterface ni = nets.nextElement();

            // skip loopback
            if (ni.isLoopback() || !ni.isUp()) continue;

            Enumeration<InetAddress> addrs = ni.getInetAddresses();
            while (addrs.hasMoreElements()) {
                InetAddress addr = addrs.nextElement();

                // skip IPv6
                if (addr instanceof Inet4Address) {
                    return addr;
                }
            }
        }
        return InetAddress.getLoopbackAddress(); // fallback
    }
}