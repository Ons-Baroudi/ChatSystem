package main.resources;

import javax.xml.crypto.Data;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class UDPListener {
    protected static final int port= 4446;
    public void sendMessage(String payload)throws IOException {
        InetAddress group = InetAddress.getByName("127.0.0.1");
        byte[] data= payload.getBytes();

        DatagramPacket packet= new DatagramPacket(data, data.length, group,port);
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.send(packet);
        }


    }
}