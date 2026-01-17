package chatsytem.Model;

import org.junit.Test;

import java.net.InetAddress;
import java.util.Objects;

import static org.junit.Assert.*;

public class UserTest {
/** User constructor 1 basic initialization test **/
    // we will not verify that the size of the login is valid here but rather in the controller
    @Test
    public void givenNonBlankTrimmedLoginInputWithoutTCPPort_WhenCreatingLogin_thenSetLoginAndDefaultTcpPort() throws Exception {
        InetAddress ip = InetAddress.getByName("127.0.0.1");

        User user = new User("Ons", ip);

        assertEquals("Ons", user.getLogin());
        assertEquals(ip, user.getUserIPaddress());

        // since the TcpPort is unknown ( no communication yet) so we verify that the TCPPort is equal to -1
        assertEquals(-1, user.getTcpPort());
    }

    /** user constructor 2 basic initialization test **/
    @Test
    public void givenNonBlankTrimmedLoginInputWithTCPPort_WhenCreatingLogin_thenSetLoginAndTcpPort() throws Exception {
        InetAddress ip = InetAddress.getByName("127.0.0.1");

        User user = new User("Ons", ip,6025);

        assertEquals("Ons", user.getLogin());
        assertEquals(ip, user.getUserIPaddress());

        // since the TcpPort is unknown ( no communication yet) so we verify that the TCPPort is equal to -1
        assertEquals(6025, user.getTcpPort());
    }

   /** constructor 1 testing Non trimmed login **/
   // we purposefully chose not to retest everything for constructor 2 because the only difference between the two was the TCPport
   @Test
    public void givenNonBlankNonTrimmedLoginInputWithoutTCPPort_whenCreatingLogin_thenSetTrimedLoginAndDefaultTcpPort() throws Exception {
        InetAddress ip = InetAddress.getByName("127.0.0.1");

        User user = new User("       John     ", ip);

        assertEquals("John", user.getLogin());
        assertEquals(ip, user.getUserIPaddress());

        // since the TcpPort is unknown ( no communication yet) so we verify that the TCPPort is equal to -1
        assertEquals(-1, user.getTcpPort());
    }

    /** exceptions handling tests **/
    @Test
    public void givenBlankLoginInput_whenCreatingLogin_thenRaiseIllegalArgumentException() throws Exception {
        InetAddress ip = InetAddress.getByName("127.0.0.1");
        try {
            new User("   ", ip);
            fail("Expected IllegalArgumentException to be thrown");
        } catch (IllegalArgumentException e) {
            // works well so we don't do anything
        }
    }

    @Test
    public void givenNonBlankLoginInputAndNoIp_whenCreatingLogin_thenRaiseNullPointerException() throws NullPointerException {
        try {
            new User("Ons", null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {

        }
    }

  /** login update tests **/
    @Test
    public void givenNewLoginInput_whenAlreadyExistingLogin_thenUpdateLogin() throws Exception {
        InetAddress ip = InetAddress.getByName("127.0.0.1");
        User user = new User("Ons", ip);

        user.setLogin("Kenza");

        assertEquals("Kenza", user.getLogin());
    }
}