
import java.io.IOException;
import java.net.InetAddress;
import java.util.Scanner;

public class App {

    public static void main(String[] args) throws Exception {

      ContactList c1 = ContactList.getInstance();
      ContactList c2= ContactList.getInstance();
      System.out.println("meme instance?"+ (c1==c2));
      c1.addnewUser(new User("ons",InetAddress.getLocalHost()));
        c2.showUsersLogins();

}}



