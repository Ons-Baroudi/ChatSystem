package chatsytem.Network;


import org.junit.Test;

import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.SocketException;
import chatsytem.Network.NetworkUtils;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
public class NetworkUtilsTest {

    /** testing that the LocalIP isn't null  **/
    @Test
    public void givenSession_whengetRealLocalIP_thenReturnNonNull() throws SocketException {
        InetAddress AddrLocale = NetworkUtils.getRealLocalIP();
        assertNotNull(AddrLocale);
    }

    /** testing that the LocalIP isn't null  **/
    @Test
    public void givenSession_whengetRealLocalIP_thenIPloopbackOrIpv4() throws SocketException {
        InetAddress AddrLocale = NetworkUtils.getRealLocalIP();
        // if it's an IPv4 address its length will be 4
        boolean isIpv4 = AddrLocale.getAddress() != null && AddrLocale.getAddress().length == 4;
        // else it's gonna be null
        boolean isLoopback = AddrLocale.getAddress() != null && AddrLocale.isLoopbackAddress();
        assertTrue(isIpv4 ||isLoopback);
    }

    @Test
    public void givenSession_whenNotLocalHost_thenIsIPv4() throws SocketException {
        InetAddress AddrLocale = NetworkUtils.getRealLocalIP();

        if (!AddrLocale.isLoopbackAddress()) {
            assertEquals(4, AddrLocale.getAddress().length);
        }
    }

    @Test
    public void givenSession_whenRealLocalIP_thenNeverReturnIPv6() throws SocketException {
        InetAddress AddrLocale = NetworkUtils.getRealLocalIP();

        assertTrue(AddrLocale.isLoopbackAddress() || AddrLocale instanceof Inet4Address);
        assertFalse(AddrLocale instanceof Inet6Address);
    }

    @Test
    public void givenSession_whenRealLocalIP_ThenCanBeCalledMultipleTimes() throws SocketException {
        for (int i = 0; i < 5; i++) {
            InetAddress AddrLocale = NetworkUtils.getRealLocalIP();
            assertNotNull(AddrLocale);
        }
    }

    @Test
    public void givenSession_WhengetRealLocalIP_returnsNonEmptyHostAddress() throws SocketException {
        InetAddress AddrLocale = NetworkUtils.getRealLocalIP();
        assertNotNull(AddrLocale.getHostAddress());
        assertFalse(AddrLocale.getHostAddress().trim().isEmpty());
    }

}
