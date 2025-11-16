package chatsytem;

import java.io.IOException;
import java.net.*;


public class BroadcastSender {
    private final int port = 4450;

    void sendMessage(String payload) throws IOException {

        //convertir message to bytes
        byte[] data = payload.getBytes();

        //Broadcasting address
        InetAddress server= InetAddress.getByName("255.255.255.255");

        //UDP socket creation
        DatagramSocket socket=new DatagramSocket();
        socket.setBroadcast(true);

        //datagramPacket creation
        DatagramPacket dataSent= new DatagramPacket(data,data.length,server,UDPListener.port);

        // sending message through socket
        socket.send(dataSent);
        System.out.println("BC sent: "+ payload);

        //closing socket
        socket.close();

    }

    public void sendJoin(String login, InetAddress userIPaddress) throws IOException {
        sendMessage("JOIN;"+login+";"+userIPaddress);
    }

    public void sendRename(String oldLogin, String newLogin) throws IOException {
        sendMessage("RENAME;"+oldLogin+";"+newLogin);
    }

    public void sendLeave(String login) throws IOException {
        sendMessage("LEAVE;"+login);
    }

    public void sendWhoIAM(String login, InetAddress userIPaddress) throws IOException {
        sendMessage("WHOIAM;"+login+";"+userIPaddress);
    }





}