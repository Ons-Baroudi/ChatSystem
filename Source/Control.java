package Source;
import java.net.*;
import java.util.List;

public class Control {
    //variables
    private static final int MIN_SIZE_LOGIN= 3 ; 
    private static final int MAX_SIZE_LOGIN= 16 ;
    //start listening before sending login

    // Fonctions
       //constraints login validity
    private boolean is_size_valid(String login){
        
    }
    private boolean is_unique_in_List(String login, List<String> connectedUsers) {
        
    }
    public boolean is_valid (String login, List<String> connectedUsers)
    {
        // is size 
    }

      //editing login
    public void create_login(String login, InetAddress userIPadress ) {
        
    }
    public void update_login(String lastLogin, String newLogin, InetAddress userIPaddress){
        
    }
      // connection
    public int connect(String login,InetAddress userIPaddress) {
    }
    public int disconnect(String login,InetAddress userIPaddress) {
    }


}
