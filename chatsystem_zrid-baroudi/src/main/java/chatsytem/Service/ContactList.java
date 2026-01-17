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
 *  * - Les maps utilisées sont des ConcurrentHashMap afin de supporter plusieurs threads  *
 *  * Pattern : *
 *  -utilisation Singleton : afin d'avoir une seule instance globale accessible via getInstance() */

public class ContactList {
    //Singleton pattern pour INSTANCE
    private static ContactList INSTANCE;
    private  final Map<String, InetAddress> connectedUsersMap = new ConcurrentHashMap<>();
    // getInstance est notre unique accès à Contact
    // on utilise le terme "synchronized" afin qu'il n'yait pas plus d'un thread qui appelle getInstance à un instant t
    public static synchronized ContactList getInstance(){
        if(INSTANCE==null){
            INSTANCE=new ContactList();
        }
        return INSTANCE;
    }
    //le constructeur empêche la construction d'une autre ContactList
    private ContactList(){
    }

    //pour chaque utilisateur qui se connecte, on va stocker son numero de port
    private final Map<String,Integer> userTCPports= new ConcurrentHashMap<>();

    // IP getter
    public InetAddress getIp(String login) {
        return connectedUsersMap.get(login);
    }

    //TCP getteur pour le port sur lequel le client est connecté
    public Integer getTCPport(String login)
    {
        return userTCPports.get(login);
    }

  // methode ajout utilisateur
    public void addnewUser(User user1) {
        String login1 = user1.getLogin();
        InetAddress addressIP1 = user1.getUserIPaddress();
        connectedUsersMap.put(login1, addressIP1);
        userTCPports.put(login1, user1.getTcpPort());
    }

    // methode suppression utilisateur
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

    // methode changement de nom utilisateur
    public boolean rename(String oldLogin, String newLogin){
        if (connectedUsersMap.containsKey(oldLogin) && !connectedUsersMap.containsKey(newLogin)) {
            InetAddress ip = connectedUsersMap.remove(oldLogin);
            connectedUsersMap.put(newLogin, ip);
            Integer tcpPort = userTCPports.remove(oldLogin);

            if (tcpPort != null) {
                userTCPports.put(newLogin, tcpPort);
            }

            return true;

        } else {
            return false;
        }
    }

    // methode deconnexion utilisateur
    public void disconnect(String login) throws UnknownHostException {
        connectedUsersMap.remove(login);
        System.out.println("chatsytem.Model.User "+login+" disconnected, the login " + login + " is now free");
    }

    // methode recuperation ensemble des logins
    public List<String> getAllLogins() {
        List<String> res = new ArrayList<>(connectedUsersMap.keySet());
        Collections.sort(res, String.CASE_INSENSITIVE_ORDER);
        return res;
    }

    // methode ajoutée afin de permettre les tests unitaires
    public  boolean exists(String loginU) {
        if (connectedUsersMap.isEmpty()) {
            return false;
        } else if (connectedUsersMap.containsKey(loginU)) {
            return true;
        } else {
            return false ;
        }
    }
}