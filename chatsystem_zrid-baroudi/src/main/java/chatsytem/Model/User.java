package chatsytem.Model;

import java.net.InetAddress;
import java.util.Objects;

/**
 * This class represents a distant user (contact) he is identified by:
 * - a login
 * - an IP address
 * - a TCP port (in order to initialize the chat)
 *

 */
public class User {

    // login that we will be able to change with rename
    private String login;

    // IP address final because we shouldn't change it
    private final InetAddress userIPaddress;

    // TCP port that can be changed if necessary
    private int tcpPort;

    // constructor 1 without TCP
    public User(String login, InetAddress userIPaddress) {
        this(login, userIPaddress, -1);
    }
  // constructor 2 with TCP port
    public User(String login, InetAddress userIPaddress, int tcpPort) {
        this.login = requireNonBlank(login, "login");
        this.userIPaddress = Objects.requireNonNull(userIPaddress, "userIPaddress");
        this.tcpPort = tcpPort;
    }

   // login getter
    public String getLogin() {
        return login;
    }

    // UserIPaddress getter
    public InetAddress getUserIPaddress() {
        return userIPaddress;
    }
    // TCPport getter
    // if constructor 1 returns -1 if not defined yet or the value defined in constructor 2
    public int getTcpPort() {
        return tcpPort;
    }

    // used when receiving a rename
    public void setLogin(String newLogin) {
        this.login = requireNonBlank(newLogin, "newLogin");
    }

    //used when receiving a JOIN/WHOIAM on TCPPort
    public void setTcpPort(int tcpPort) {
        this.tcpPort = tcpPort;
    }

    @Override
    public String toString() {
        return "User{" +
                "login='" + login + '\'' +
                ", ip=" + userIPaddress.getHostAddress() +
                ", tcpPort=" + tcpPort +
                '}';
    }
    // method to verify that we don't have a null name input
    private static String requireNonBlank(String s, String name) {
        if (s == null || s.trim().isEmpty()) {
            throw new IllegalArgumentException(name + " must not be null/blank");
        }
        return s.trim();
    }
}
