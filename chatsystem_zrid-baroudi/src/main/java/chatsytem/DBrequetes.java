package chatsytem;

import java.net.InetAddress;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class DBrequetes {
    //Singleton pattern for INSTANCE
    private String dbPath;


 private DBinit myDBinit;
    //on peut insert un user
    //Update son login
    //delete un user une fois
    //read
    public DBrequetes(String dbPath) throws IllegalArgumentException {
        if (dbPath==null ||  dbPath.isBlank()) {
            System.out.println("Path vide ou inexistant");
        }
        else {
            this.dbPath = dbPath;
        }
    }

    // ouvrir connection
    public Connection openConnection() throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite:"+dbPath);
    }
    public void insertUser(String ip, String login) throws SQLException {
        String sql = "INSERT INTO \"User\"(ip, login) VALUES(?, ?)";
        try (Connection c = openConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, ip);
            ps.setString(2, login);
            ps.executeUpdate();
        }
    }

    public boolean updateUserLogin(String ip, String newLogin) throws SQLException {
        String sql = "UPDATE \"User\" SET login = ? WHERE ip = ?";
        try (Connection c = openConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, newLogin);
            ps.setString(2, ip);
            // executeUpdate() returns the number of rows updated
            return ps.executeUpdate() > 0;
        }

    }
    public boolean deleteUser(String ip) throws SQLException {
        String sql = "DELETE FROM \"User\" WHERE ip = ?";
        try (Connection c = openConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, ip);
            return ps.executeUpdate() > 0;
        }
    }

    //on crée une conversation si elle n'existe pas , sinon on get celle qui existe deja

    public int getOrCreateConversation(String logU1, String logU2) throws SQLException {

        String ip1 = logU1;
        String ip2 = logU2;

        if (ip1.compareTo(ip2) > 0) {
            String val = ip1;
            ip1 = ip2;
            ip2 = val;
        }

        // ✅ conversationID (pas id)
        String select = "SELECT conversationID FROM \"Conversations\" WHERE ip1=? AND ip2=?";

        try (Connection c = openConnection();
             PreparedStatement ps = c.prepareStatement(select)) {

            ps.setString(1, ip1);
            ps.setString(2, ip2);

            var rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("conversationID");
            }
        }

        String insert = "INSERT INTO \"Conversations\"(ip1,ip2) VALUES (?,?)";
        try (Connection c = openConnection();
             PreparedStatement ps = c.prepareStatement(insert)) {

            ps.setString(1, ip1);
            ps.setString(2, ip2);
            ps.executeUpdate();
        }

        // re-select
        try (Connection c = openConnection();
             PreparedStatement ps = c.prepareStatement(select)) {

            ps.setString(1, ip1);
            ps.setString(2, ip2);

            var rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("conversationID");
            }
        }

        throw new SQLException("erreur de creation de la convo");
    }


    public void insertMessage(String userA, String userB,
                              String senderIP, String content, String sentAt)
            throws SQLException {

        int convId = getOrCreateConversation(userA, userB);

        String sql =
                "INSERT INTO \"Messages\"(conversationID, senderIP, contenu, sent_at) VALUES(?, ?, ?, ?)";

        try (Connection c = openConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, convId);
            ps.setString(2, senderIP);
            ps.setString(3, content);
            ps.setString(4, sentAt);
            ps.executeUpdate();
        }
    }

    public List<String[]> getMessages(String userA, String userB) throws SQLException {

        String ip1 = userA;
        String ip2 = userB;

        if (ip1.compareTo(ip2) > 0) {
            String tmp = ip1;
            ip1 = ip2;
            ip2 = tmp;
        }

        Integer convId;

        String sqlConv = "SELECT conversationID FROM \"Conversations\" WHERE ip1=? AND ip2=?";
        try (Connection c = openConnection();
             PreparedStatement ps = c.prepareStatement(sqlConv)) {

            ps.setString(1, ip1);
            ps.setString(2, ip2);
            var rs = ps.executeQuery();
            if (!rs.next()) return new java.util.ArrayList<>();
            convId = rs.getInt("conversationID");
        }

        String sqlMsg =
                "SELECT senderIP, contenu, sent_at FROM \"Messages\" " +
                        "WHERE conversationID=? ORDER BY sent_at ASC";

        List<String[]> res = new java.util.ArrayList<>();
        try (Connection c = openConnection();
             PreparedStatement ps = c.prepareStatement(sqlMsg)) {

            ps.setInt(1, convId);
            var rs = ps.executeQuery();
            while (rs.next()) {
                res.add(new String[]{
                        rs.getString("senderIP"),
                        rs.getString("contenu"),
                        rs.getString("sent_at")
                });
            }
        }
        return res;
    }




}
