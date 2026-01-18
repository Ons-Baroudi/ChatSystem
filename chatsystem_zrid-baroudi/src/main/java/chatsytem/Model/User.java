package chatsytem.Model;

import java.net.InetAddress;
import java.util.Objects;

/**
 * Cette classe représente un utilisateur distant (contact). Il est identifié par :
 * - un login
 * - une adresse IP
 * - un port TCP (afin d'initialiser la discussion)
 */

public class User {

    private String login;
    private final InetAddress userIPaddress;
    private int tcpPort;
    public User(String login, InetAddress userIPaddress) {
        this(login, userIPaddress, -1);
    }
    public User(String login, InetAddress userIPaddress, int tcpPort) {
        this.login = requireNonBlank(login, "login");
        this.userIPaddress = Objects.requireNonNull(userIPaddress, "userIPaddress");
        this.tcpPort = tcpPort;
    }

    public String getLogin() {
        return login;
    }
    public InetAddress getUserIPaddress() {
        return userIPaddress;
    }
    public int getTcpPort() {
        return tcpPort;
    }

    // utilisé lors de la réception d’un RENAME
    public void setLogin(String newLogin) {
        this.login = requireNonBlank(newLogin, "newLogin");
    }

    // utilisé lors de la réception d’un JOIN/WHOIAM sur le port TCP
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
    // méthode pour vérifier que le nom fourni en entrée n’est pas null
    private static String requireNonBlank(String s, String name) {
        if (s == null || s.trim().isEmpty()) {
            throw new IllegalArgumentException(name + " must not be null/blank");
        }
        return s.trim();
    }
}
