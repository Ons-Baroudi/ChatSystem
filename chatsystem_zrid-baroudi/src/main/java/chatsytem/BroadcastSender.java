package chatsytem;

import java.io.IOException;
import java.net.*;


public class BroadcastSender {
    private final int port = 4450;

    void sendMessage(String payload) throws IOException {

        //on commence par convertir le message en bytes
        byte[] data = payload.getBytes();

        //adresse de BC de tous les utilisateurs
        InetAddress server= InetAddress.getByName("255.255.255.255");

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

    /*public void sendEcho(String payloadSender) throws UnknownHostException, SocketException {
        byte[] data =payloadSender.getBytes();
        DatagramSocket socket=new DatagramSocket();
        socket.setBroadcast(true);
        InetAddress usersConnected= InetAddress.getByName("255.255.255.255");
        DatagramPacket dataSent= new DatagramPacket(data,data.length,usersConnected,UDPListener.port);
        socket .s
    }*/


    //notre protocol pour le moment sera: 1)connexion 2)Renommage 3) deconnexion
    public void sendJoin(String login, InetAddress userIPaddress) throws IOException {
        sendMessage("JOIN;"+login+";"+userIPaddress);
    }
    public void sendRename(String oldLogin, String newLogin) throws IOException {
        sendMessage("RENAME;"+oldLogin+";"+newLogin);
    }
    public void sendLeave(String login) throws IOException {
        sendMessage("LEAVE;"+login);
    }

     public void sendWHOIS(String login, InetAddress userIPaddress) throws IOException {
         sendMessage("WHOIS ; "+login+";"+userIPaddress);

     }

    public void sendWhoIAM(String login, InetAddress userIPaddress) throws IOException {
        sendMessage("WHOIAM ;"+login+";"+userIPaddress);
    }



}