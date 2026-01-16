package chatsytem.Model;

import java.net.InetAddress;
import java.util.Objects;

/**
 * Représente un utilisateur distant (contact) identifié par :
 * - un login (pseudo)
 * - une adresse IP
 * - un port TCP (pour initier le chat)
 *

 */
public class User {

    /** Pseudo (peut changer via RENAME). */
    private String login;

    /** IP du contact (ne devrait pas changer dans un scénario normal). */
    private final InetAddress userIPaddress;

    /** Port TCP du contact (peut être mis à jour si besoin). */
    private int tcpPort;

    public User(String login, InetAddress userIPaddress) {
        this(login, userIPaddress, -1);
    }

    public User(String login, InetAddress userIPaddress, int tcpPort) {
        this.login = requireNonBlank(login, "login");
        this.userIPaddress = Objects.requireNonNull(userIPaddress, "userIPaddress");
        this.tcpPort = tcpPort; // -1 possible si inconnu
    }

    public String getLogin() {
        return login;
    }

    public InetAddress getUserIPaddress() {
        return userIPaddress;
    }

    /**
     * Port TCP du contact.
     * Convention : -1 = inconnu/non défini.
     */
    public int getTcpPort() {
        return tcpPort;
    }

    /** Utilisé quand on reçoit un RENAME. */
    public void setLogin(String newLogin) {
        this.login = requireNonBlank(newLogin, "newLogin");
    }

    /** Utilisé quand on reçoit JOIN/WHOIAM avec le port. */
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

    private static String requireNonBlank(String s, String name) {
        if (s == null || s.trim().isEmpty()) {
            throw new IllegalArgumentException(name + " must not be null/blank");
        }
        return s.trim();
    }
}
