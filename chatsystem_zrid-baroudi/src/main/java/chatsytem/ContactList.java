package chatsytem;

import java.net.*;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ContactList {
    // we use ConcurrentHashMap instead of HashMap because it's thread-safe
    private static ContactList INSTANCE;
    //Rappel: develop en singleton pattern le Map
    //pour le singleton j'ai supprimé static pour qu'elle devienne une variabled'instance et non plus statique globale
    private  final Map<String, InetAddress> connectedUsersMap = new ConcurrentHashMap<>();
   //aussi, il faut que plsu aucune méthode ne doit être static sauf getInstance

    //maintenant, l'idée est d'ajouter une méthode getinsatnce() qui va être notre porte d'entrée unique vers la seule instance
    //la première fois qu'on appelle chatsytem.ContactList.getInstance() , on crée une liste de conatc et tout le monde recupère la même list
    //on pls threads à gérer, dans udp, app et il y'aura d'autre, donc pour que eviter que deux threads appellent getinstance au même temps et créent un conflit, on a utilisé synchronized
    //threadsafe
    public static synchronized ContactList getInstance(){
        if(INSTANCE==null){
            INSTANCE=new ContactList();
        }
        return INSTANCE;
    }
    //et on ajoute un constrcuteur pour etre sur que personne ne peut faire new contactList()
    private ContactList(){

    }
    public void addnewUser(User user1) {
        String login1 = user1.getLogin();
        InetAddress addressIP1 = user1.getUserIPaddress();
        this.connectedUsersMap.put(login1, addressIP1);
    }

    public  void deleteUser(String login1) {
        // String login1 = user1.getLogin();
        this.connectedUsersMap.remove(login1);

    }

    public void showUsersLogins() {
        Set<String> Logins = this.connectedUsersMap.keySet();
        System.out.println("|------------|** List of all the logins of the connected users **|------------| \n ");
        for (String login : Logins) {
            System.out.println("Login:\n " + login);
        }

    }

    public  Boolean exists(String loginU) {
        if (this.connectedUsersMap.isEmpty()) {
            System.out.println("The list is empty! No user is connected \n ");
            return false;
        } else if (!this.connectedUsersMap.isEmpty() && this.connectedUsersMap.containsKey(loginU)) {
            System.out.println("The user " + loginU + " is already connected !\n ");
            return true;
        } else {
            System.out.println("There is no such user with the login: " + loginU + "\n ");
            return false ;
        }
    }
    //cette methode a pour but de dire si l'operation de rename s'est bien passé ou pas
    public  boolean rename(String oldLogin, String newLogin){
        if (this.connectedUsersMap.containsKey(oldLogin) && !this.connectedUsersMap.containsKey(newLogin)) {
            InetAddress ip=this.connectedUsersMap.remove(oldLogin);
            this.connectedUsersMap.put(newLogin,ip);
            return true;
        }else {
            return false;
        }
    }
    //se deconnecter
    public void disconnect(String login) throws UnknownHostException {
        this.connectedUsersMap.remove(login);
        System.out.println("chatsytem.User "+login+" disconnected, login is now free.");
    }


}