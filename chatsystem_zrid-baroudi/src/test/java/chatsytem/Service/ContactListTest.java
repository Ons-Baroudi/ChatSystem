package chatsytem.Service;

import chatsytem.Controller.Control;
import chatsytem.Model.User;
import org.junit.Test;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class ContactListTest {
    /**
     * AddingUser tests
     **/
    @Test
    public void givenNewUser_WhenAddNewUser_thenReturnTrue() throws Exception {
        ContactList list = ContactList.getInstance();
        InetAddress ip = InetAddress.getByName("127.0.0.1");
        User user = new User("Ons", ip);
        list.addnewUser(user);
        assertTrue(list.exists(user.getLogin()));
    }

    /**
     * DeleteUser tests
     **/
    @Test
    public void givenExistingUser_WhenDelete_thenReturnFalse() throws Exception {
        ContactList list = ContactList.getInstance();
        String login = "Ons";
        list.deleteUser(login);
        assertFalse(list.exists(login));
    }

    /**
     * RenameUser tests
     **/
    @Test
    public void givenExistsNewUserAndExistedOldUser_WhenRenameUser_thenReturnTrue() throws Exception {
        ContactList list = ContactList.getInstance();
        String newlogin = "Jone";
        InetAddress ip = InetAddress.getByName("127.0.0.1");
        User user = new User("Peter", ip);
        list.addnewUser(user);
        assertTrue(list.exists(user.getLogin()));
        assertTrue(list.rename(user.getLogin(), newlogin));
        assertTrue(list.exists(newlogin));
        assertFalse(list.exists(user.getLogin()));
    }

    @Test
    public void givenExistsNewUserAndDoesntExistOldUser_WhenRenameUser_thenReturnFalse() {
        ContactList list = ContactList.getInstance();
        String newlogin = "Adam";
        String nonexistentlogin = "Raymond";
        assertFalse(list.exists(nonexistentlogin));
        assertFalse(list.rename(nonexistentlogin, newlogin));
        assertFalse(list.exists(newlogin));
        assertFalse(list.exists(nonexistentlogin));
    }

    /**
     * DisconnectUser tests
     **/

    @Test
    public void givenExistentUser_WhenDisconnect_thenReturnTrue() throws UnknownHostException {
        ContactList list = ContactList.getInstance();
        String alreadyusedlogin = "Jone";
        list.disconnect(alreadyusedlogin);
        assertFalse(list.exists(alreadyusedlogin));
    }

    @Test
    public void givenNonExistentUser_WhenDisconnect_thenReturnFalse() throws UnknownHostException{
        ContactList list = ContactList.getInstance();
        String nonusedlogin = "Jennyfer";
        assertFalse(list.exists(nonusedlogin));

        assertFalse(list.exists(nonusedlogin));

        list.disconnect(nonusedlogin);

        assertFalse(list.exists(nonusedlogin));
    }


}
