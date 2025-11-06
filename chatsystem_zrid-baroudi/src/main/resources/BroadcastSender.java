package main.resources;

import javax.xml.crypto.Data;
import java.io.IOException;
import java.net.*;


public class BroadcastSender {
    private final int port = 4446;

    void sendMessage(String payload) throws IOException {

        //on commence par convertir le message en bytes
        byte[] data = payload.getBytes();

        //adresse de BC de tous les utilisateurs
        InetAddress server= InetAddress.getByName("127.0.0.0");

        //creation du socket udp
        DatagramSocket socket=new DatagramSocket();
        socket.setBroadcast(true);
        //on crée le packet mnt
        DatagramPacket dataSent= new DatagramPacket(data,data.length,server,UDPListener.port);


        //on envoie le message
        socket.send(dataSent);
        System.out.println("BC sent: "+ payload);

        //on ferme le sokcet
        socket.close();



    }

    //notre protocol pour le moment sera: 1)connexion 2)Renommage 3) deconnexion
    public void sendJoin(String login, InetAddress userIPaddress) throws IOException {
        sendMessage("JOIN; "+login+";"+userIPaddress);
    }
    public void sendRename(String oldLogin, String newLogin) throws IOException {
        sendMessage("Rename; "+oldLogin+";"+newLogin);
    }
    public void sendLeave(String login) throws IOException {
        sendMessage("Leave;  "+login);
    }




}