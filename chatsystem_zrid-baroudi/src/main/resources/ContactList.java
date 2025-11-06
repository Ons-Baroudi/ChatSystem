package main.resources;

import java.util.HashMap;
import java.net.*;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ContactList {
    // we use ConcurrentHashMap instead of HashMap because it's thread-safe
    //Rappel: develop en singleton pattern le Map
    private static final Map<String, InetAddress> connectedUsersMap = new ConcurrentHashMap<>();
    public static void addnewUser(User user1) {
        String login1 = user1.getLogin();
        InetAddress addressIP1 = user1.getUserIPaddress();
        connectedUsersMap.put(login1, addressIP1);
    }

    public static void deleteUser(String login1) {
        // String login1 = user1.getLogin();
        connectedUsersMap.remove(login1);

    }

    public void showUsersLogins() {
        Set<String> Logins = connectedUsersMap.keySet();
        System.out.println("|------------|** List of all the logins of the connected users **|------------| \n ");
        for (String login : Logins) {
            System.out.println("Login:\n " + login);
        }

    }

    public static Boolean exists(String loginU) {
        if (connectedUsersMap.isEmpty()) {
            System.out.println("The list is empty! No user is connected \n ");
            return false;
        } else if (!connectedUsersMap.isEmpty() && connectedUsersMap.containsKey(loginU)) {
            System.out.println("The user " + loginU + " is already connected !\n ");
            return true;
        } else {
            System.out.println("There is no such user with the login: " + loginU + "\n ");
            return false ;
        }
    }
    //cette methode a pour but de dire si l'operation de rename s'est bien passé ou pas
    public static boolean rename(String oldLogin, String newLogin){
        if (connectedUsersMap.containsKey(oldLogin) && !connectedUsersMap.containsKey(newLogin)) {
            InetAddress ip=connectedUsersMap.remove(oldLogin);
            connectedUsersMap.put(newLogin,ip);
            return true;
        }else {
            return false;
        }
    }
    //se deconnecter
    public void disconnect(String login) throws UnknownHostException {
        connectedUsersMap.remove(login);
        System.out.println("User "+login+" disconnected, login is now free.");
    }


}