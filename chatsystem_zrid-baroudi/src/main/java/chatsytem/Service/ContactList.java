package chatsytem.Service;
import chatsytem.Model.User;

import java.net.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
/** * Liste (en mémoire) des utilisateurs connectés. *
 *  * Cette classe centralise l'état "qui est connecté" et permet :
 *  * - d'associer un login to IP *
 *  *- d'associer un login to portTCP
 *  * - de lister, vérifier l'existence, renommer et déconnecter des utilisateurs *
 *  * Concurrence :
 *  * - Les maps sont des ConcurrentHashMap pour supporter plusieurs threads (handlers réseau, UI, etc.) *
 *  * Pattern : *
 *  - Singleton : une seule instance globale accessible via getInstance(). */
public class ContactList {
    //Singleton pattern for INSTANCE
    private static ContactList INSTANCE;
    private  final Map<String, InetAddress> connectedUsersMap = new ConcurrentHashMap<>();
    // getInstance is our unique way to access the Contact
    // we use the word "synchronized" so that no threads call getInstance at the same time
    public static synchronized ContactList getInstance(){
        if(INSTANCE==null){
            INSTANCE=new ContactList();
        }
        return INSTANCE;
    }
    //the constructor makes it impossible to create other ContactList
    private ContactList(){
    }
    //pour les connexions de plusieurs utilisateurs , on va stocker pour chacun son numero de port
    private final Map<String,Integer> userTCPports= new ConcurrentHashMap<>();
    public InetAddress getIp(String login) {
        return connectedUsersMap.get(login);
    }
    //un getteur pour le port sauquel le client est connecté
    public Integer getTCPport(String login)
    {
        return userTCPports.get(login);
    }
    public void addnewUser(User user1) {
        String login1 = user1.getLogin();
        InetAddress addressIP1 = user1.getUserIPaddress();
        connectedUsersMap.put(login1, addressIP1);
        userTCPports.put(login1, user1.getTcpPort());
    }
    public  void deleteUser(String login1) {
        connectedUsersMap.remove(login1);
    }
    public void showUsersLogins() {
        Set<String> Logins = connectedUsersMap.keySet();
        System.out.println("|------------|** List of all the logins of the connected users **|------------| \n ");
        for (String login : Logins) {
            System.out.println("Login: " + login);
        }
    }
    public  boolean exists(String loginU) {
        if (connectedUsersMap.isEmpty()) {
            //System.out.println("The list is empty! No user is connected \n ");
            return false;
        } else if (connectedUsersMap.containsKey(loginU)) {
            //System.out.println("The user " + loginU + " is already connected !\n ");
            return true;
        } else {
            //System.out.println("There is no such user with the login: " + loginU + "\n ");
            return false ;
        }
    }
    public boolean rename(String oldLogin, String newLogin){
        if (connectedUsersMap.containsKey(oldLogin) && !connectedUsersMap.containsKey(newLogin)) {
            // Mettre à jour connectedUsersMap
            InetAddress ip = connectedUsersMap.remove(oldLogin);
            connectedUsersMap.put(newLogin, ip);
            // ✅ AJOUT : Mettre à jour userTCPports aussi !
            Integer tcpPort = userTCPports.remove(oldLogin);
            if (tcpPort != null) {
                userTCPports.put(newLogin, tcpPort);
            }
            return true;
        } else {
            return false;
        }
    }

    public void disconnect(String login) throws UnknownHostException {
        connectedUsersMap.remove(login);
        System.out.println("chatsytem.Model.User "+login+" disconnected, the login " + login + " is now free");
    }
    public List<String> getAllLogins() {
        List<String> res = new ArrayList<>(connectedUsersMap.keySet());
        Collections.sort(res, String.CASE_INSENSITIVE_ORDER);
        return res;
    }
}