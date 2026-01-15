package chatsytem;

import java.net.InetAddress;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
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


}
