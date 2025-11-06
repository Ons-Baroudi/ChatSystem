package test;

import src.Control;
import junit.framework.*;
import org.junit.Test;

import static org.junit.Assert.*;


public class TestControl extends TestCase{

    Control C1 = new Control();
    @Test
    public void test_is_size_valid() throws Exception {

        assertEquals(true,C1.validateName ("Kenza"));
        assertEquals(false,C1.validateName ("Kenzaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"));
        assertEquals(false,C1.validateName ("Ke"));
    }
}