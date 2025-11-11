
import java.awt.*;
import java.net.*;
import java.util.List;
import java.util.Map;

public class Control {
    //variables

    private static final int MIN_SIZE_LOGIN= 3 ;
    private static final int MAX_SIZE_LOGIN= 16 ;
    //start listening before sending login


    // Fonctions
    //constraints login validity
    private boolean is_size_valid(String login){
        if (login.length()>MAX_SIZE_LOGIN){
            System.out.println("Login: " + login + " is too long, choose a login shorter than" + MAX_SIZE_LOGIN + "\n");
            return false;
        } else if ( login.length()< MIN_SIZE_LOGIN) {
            System.out.println("Login: " + login + " is too short, choose a login longer than " +MIN_SIZE_LOGIN + "\n");
            return false;
        } else {
            System.out.println("Valid size for Login:" + login +"\n");
            return true;
        }
    }

    public ContactList getContactList() {
        return ContactList.getInstance();
    }

    // cette méthode est un helper qui nous permet de faire les tests unitaires pour is_size_valid
    public boolean validateName(String s) {
        return is_size_valid(s);
    }
    private boolean is_unique_in_List(String login) {

        if (ContactList.getInstance().exists(login)) {
            System.out.println("Please choose another login, the login: "+login+ "is already taken!");
            return !ContactList.getInstance().exists(login);
        } else {
            System.out.println("Welcome "+login+ "! Login is available :)");
            return !ContactList.getInstance().exists(login);
        }

    }
    public boolean is_valid (String login){
        if (is_size_valid(login )&& is_unique_in_List(login)){
            System.out.println("Welcome "+login+ "! Your Login is valid :) \n");
            return true;
        } else {
            System.out.println("This login is not valid! \n");
            return false;
        }

    }

    //editing login
    public boolean create_login(String login, InetAddress userIPadress ) {
        if (is_valid(login)){
            ContactList.getInstance().addnewUser(new User(login,userIPadress));
            return true;
        }
        return false ;
    }
    public boolean update_login(String lastLogin, String newLogin, InetAddress userIPaddress){
        if(is_valid(newLogin)){
            boolean success= ContactList.getInstance().rename(lastLogin,newLogin);
            if (success){
                System.out.println("Login updated with success!");
            }else {
                System.out.println("Failure! Couldn't update the login");
            }
            return  success;
        }
        return false;
    }
    //se deconnecter
    public void disconnect(String login) throws UnknownHostException {
        ContactList.getInstance().disconnect(login);

    }

}
