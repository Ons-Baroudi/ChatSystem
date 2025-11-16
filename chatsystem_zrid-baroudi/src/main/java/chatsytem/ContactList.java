package chatsytem;

import java.net.*;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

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
    public void addnewUser(User user1) {
        String login1 = user1.getLogin();
        InetAddress addressIP1 = user1.getUserIPaddress();
        connectedUsersMap.put(login1, addressIP1);
    }

    public  void deleteUser(String login1) {
        connectedUsersMap.remove(login1);
    }

    public void showUsersLogins() {
        Set<String> Logins = connectedUsersMap.keySet();
        System.out.println("|------------|** List of all the logins of the connected users **|------------| \n ");
        for (String login : Logins) {
            System.out.println("Login:\n " + login);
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

    public  boolean rename(String oldLogin, String newLogin){
        if (connectedUsersMap.containsKey(oldLogin) && !connectedUsersMap.containsKey(newLogin)) {
            InetAddress ip=connectedUsersMap.remove(oldLogin);
            connectedUsersMap.put(newLogin,ip);
            return true;
        }else {
            //System.out.println("This login is already used.Please choose another one");
            return false;
        }
    }

    public void disconnect(String login) throws UnknownHostException {
        connectedUsersMap.remove(login);
        System.out.println("chatsytem.User "+login+" disconnected, the login " + login + " is now free");
    }


}