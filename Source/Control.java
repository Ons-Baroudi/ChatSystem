package Source;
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
            System.out.println("This login is too long, choose a login shorter than" + MAX_SIZE_LOGIN + "\n");
            return false ;
        } else if ( login.length()< MIN_SIZE_LOGIN) {
            System.out.println("This login is too short, choose a login longer than " +MIN_SIZE_LOGIN + "\n");
            return false ;
        } else {
            System.out.println("Valid login size \n");
            return true;
        }
    }
    private boolean is_unique_in_List(String login) {

            if (ContactList.exists(login)) {
                System.out.println("Please choose another login, the login: "+login+ "is already taken!");
                return !ContactList.exists(login);
            } else {
                System.out.println("Welcome "+login+ "! Login is available :)");
                return !ContactList.exists(login);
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
    public void create_login(String login, InetAddress userIPadress ) {
        
    }
    public void update_login(String lastLogin, String newLogin, InetAddress userIPaddress){
        
    }




}
