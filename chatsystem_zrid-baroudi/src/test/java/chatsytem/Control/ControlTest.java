package chatsytem.Control;
import chatsytem.Controller.Control;
import chatsytem.Model.User;
import chatsytem.Service.ContactList;
import org.junit.Test;

import java.net.InetAddress;
import java.util.Objects;

import static org.junit.Assert.*;
public class ControlTest {

/** ValidateName tests **/
    @Test
    public void givenNameInput_WhenNameValidSize_thenReturnTrue() {
        Control myControler= new Control();
        String s = "Kenza";
        assertTrue(myControler.validateName(s));
    }
    @Test
    public void givenNameInput_WhenNameCharInfToMin_thenReturnFalse() {
        Control myControler= new Control();
        String s = "Ke";
        assertFalse(myControler.validateName(s));
    }

    @Test
    public void givenNameInput_WhenNameCharSupToMax_thenReturnFalse() {
        Control myControler= new Control();
        String s = "Keeeeeeeeeeeeeeeeeeeeeeeeeeeeeeee";
        assertFalse(myControler.validateName(s));
    }

    /** CreateLogin tests **/
    @Test
    public void givenValidLoginAndNonNullUserIPAddress_WhenCreateLogin_thenReturnTrue() throws Exception {
        Control myControler= new Control();
        String login = "Kenza";
        InetAddress userIPaddress = InetAddress.getByName("127.0.0.1");
        assertTrue(myControler.create_login(login,userIPaddress));
    }

    @Test
    public void givenValidLoginAndNullUserIPAddress_WhenCreateLogin_thenReturnFalse() {
        Control myControler= new Control();
        String login = "Kenza";
        assertFalse(myControler.create_login(login,null));

    }

    @Test
    public void givenNonValidLoginAndNonNullUserIPAddress_WhenCreateLogin_thenReturnFalse() throws Exception{
        Control myControler= new Control();
        String login = "Ke";
        InetAddress userIPaddress = InetAddress.getByName("127.0.0.1");
        assertFalse(myControler.create_login(login,userIPaddress));

    }

    /** Unique login in list tests **/

    @Test
    public void givenUnusedLoginInList_WhenVerifyValidity_thenReturnTrue() throws Exception {
        Control myControler= new Control();
        String login = "John";
        InetAddress userIPaddress = InetAddress.getByName("127.0.0.1");
        assertTrue(myControler.create_login(login,userIPaddress));
        // from now on we'll be testing if adding a second login will be accepted or not
        String login2 = "Mark";
        assertTrue(myControler.is_valid(login2));

    }
    // we don't reuse the same names we used earlier in the c
    @Test
    public void givenAlreadyUsedLoginInList_WhenVerifyIsUniqueInList_thenReturnFalse() throws Exception{
        Control myControler= new Control();
        String login = "Kim";
        InetAddress userIPaddress = InetAddress.getByName("127.0.0.1");
        assertTrue(myControler.create_login(login,userIPaddress));
        // from now on we'll be testing if adding a second login will be accepted or not
        String login2 = "Kim";
        assertFalse(myControler.is_valid(login2));

    }
    /** Update login in list tests **/

    @Test
    public void givenNewValidLogin_WhenVerifyUpdateLogin_thenReturnTrue() throws Exception {
        Control myControler= new Control();
        String lastLogin = "Maria";
        InetAddress userIPaddress = InetAddress.getByName("127.0.0.1");
        assertTrue(myControler.create_login(lastLogin,userIPaddress));
        // from now on we'll be testing if changing the login will be accepted or not
        String newLogin = "Ons";
        assertTrue(myControler.update_login(lastLogin,newLogin,userIPaddress));

    }
    @Test
    public void givenNewAlreadyUsedLogin_WhenVerifyUpdateLogin_thenReturnFalse() throws Exception {
        Control myControler= new Control();
        String lastLogin = "Bob";
        String otherLogin = "Alice";
        InetAddress userIPaddress = InetAddress.getByName("127.0.0.1");
        InetAddress userIPaddressother = InetAddress.getByName("192.168.1.10");
        assertTrue(myControler.create_login(lastLogin,userIPaddress));
        assertTrue(myControler.create_login(otherLogin,userIPaddressother));
        // from now on we'll be testing if changing the login will be accepted or not
        String newLogin = "Alice";
        assertFalse(myControler.update_login(lastLogin,newLogin,userIPaddress));

    }

    @Test
    public void givenNewNullLogin_WhenVerifyUpdateLogin_thenReturnFalse() throws Exception {
        Control myControler= new Control();
        String lastLogin = "Romain";
        InetAddress userIPaddress = InetAddress.getByName("127.0.0.1");
        assertTrue(myControler.create_login(lastLogin,userIPaddress));
        // from now on we'll be testing if changing the login will be accepted or not
        assertFalse(myControler.update_login(lastLogin,null,userIPaddress));

    }

    @Test
    public void givenNewValidLoginWithNulllastLogin_WhenVerifyUpdateLogin_thenReturnFalse() throws Exception {
        Control myControler= new Control();
        String newLogin = "Chan";
        InetAddress userIPaddress = InetAddress.getByName("127.0.0.1");
        // from now on we'll be testing if changing the login will be accepted or not
        assertFalse(myControler.update_login(null,newLogin,userIPaddress));

    }

    @Test
    public void givenNewUnvalidLoginSizeMin_WhenVerifyUpdateLogin_thenReturnFalse() throws Exception {
        Control myControler= new Control();
        String lastLogin = "Christopher";
        String newLogin = "Ch";
        InetAddress userIPaddress = InetAddress.getByName("127.0.0.1");
        assertTrue(myControler.create_login(lastLogin,userIPaddress));
        // from now on we'll be testing if changing the login will be accepted or not
        assertFalse(myControler.update_login(lastLogin,newLogin,userIPaddress));
    }

    @Test
    public void givenNewUnvalidLoginSizeMax_WhenVerifyUpdateLogin_thenReturnFalse() throws Exception {
        Control myControler= new Control();
        String lastLogin = "Christopher";
        String newLogin = "Chaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaan";
        InetAddress userIPaddress = InetAddress.getByName("127.0.0.1");
        // from now on we'll be testing if changing the login will be accepted or not
        assertFalse(myControler.update_login(lastLogin,newLogin,userIPaddress));
    }

    /** disconnect test **/
    @Test
    public void givenDisconnectingUser_WhenVerifyValidity_thenReturnTrue() throws Exception {
        Control myControler= new Control();
        String Login = "Felix";
        InetAddress userIPaddress = InetAddress.getByName("127.0.0.1");
        assertTrue(myControler.create_login(Login,userIPaddress));
        myControler.disconnect(Login);
        assertTrue(myControler.is_valid(Login));
    }

}
