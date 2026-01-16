package chatsytem.DataBase;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Couche d'accès aux données (DAO) : regroupe les requêtes SQL vers la base SQLite.
 *
 * Responsabilités :
 * - Ouvrir une connexion SQLite à partir d'un chemin (dbPath).
 * - CRUD basique sur la table "User" (insert / update login / delete).
 * - Gérer les conversations (getOrCreateConversation) entre deux "IPs" (ou identifiants).
 * - Insérer et lire des messages d'une conversation.
 *
 * Notes importantes :
 * - Ici, les paramètres userA/userB/logU1/logU2 sont utilisés comme "ip1/ip2" dans la DB.
 *   Autrement dit, ce sont des identifiants (souvent IP sous forme de String) et pas des logins.
 * - Les try-with-resources garantissent la fermeture des connexions et statements.
 * - Le tri ip1/ip2 sert à rendre la conversation unique quel que soit l'ordre des participants.
 */
public class DBrequetes {

    /** Chemin vers le fichier SQLite. */
    private final String dbPath;

    /**
     * Construit l'objet DBrequetes avec le chemin vers la base.
     *
     * @param dbPath chemin du fichier SQLite
     * @throws IllegalArgumentException si le chemin est null/vide
     */
    public DBrequetes(String dbPath) throws IllegalArgumentException {
        if (dbPath == null || dbPath.isBlank()) {

            throw new IllegalArgumentException("Path vide ou inexistant");
        }
        this.dbPath = dbPath;
    }

    /**
     * Ouvre une connexion JDBC vers SQLite.
     *
     * @return Connection JDBC active
     * @throws SQLException si la connexion échoue
     */
    public Connection openConnection() throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite:" + dbPath);
    }

    /**
     * Insère un utilisateur dans la table "User".
     *
     * @param ip identifiant unique (clé primaire dans la table User)
     * @param login login/pseudo (valeur modifiable)
     * @throws SQLException si l'insertion échoue (ex: ip déjà existante)
     */
    public void insertUser(String ip, String login) throws SQLException {
        String sql = "INSERT INTO \"User\"(ip, login) VALUES(?, ?)";
        try (Connection c = openConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, ip);
            ps.setString(2, login);
            ps.executeUpdate();
        }
    }

    /**
     * Met à jour le login d'un utilisateur (repéré par son ip/identifiant).
     *
     * @param ip identifiant (clé primaire)
     * @param newLogin nouveau login
     * @return true si au moins une ligne a été mise à jour, sinon false
     * @throws SQLException si la requête échoue
     */
    public boolean updateUserLogin(String ip, String newLogin) throws SQLException {
        String sql = "UPDATE \"User\" SET login = ? WHERE ip = ?";
        try (Connection c = openConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, newLogin);
            ps.setString(2, ip);

            // executeUpdate() retourne le nombre de lignes affectées
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Supprime un utilisateur de la table "User" via son ip/identifiant.
     *
     * @param ip identifiant (clé primaire)
     * @return true si une ligne a été supprimée, sinon false
     * @throws SQLException si la requête échoue
     */
    public boolean deleteUser(String ip) throws SQLException {
        String sql = "DELETE FROM \"User\" WHERE ip = ?";
        try (Connection c = openConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, ip);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Retourne l'ID d'une conversation entre deux participants, ou la crée si elle n'existe pas.
     *
     * Stratégie :
     * - On normalise l'ordre (ip1 <= ip2) pour que la paire soit unique.
     * - On cherche la conversation existante.
     * - Sinon, on insère puis on re-sélectionne l'ID.
     *
     * @param logU1 identifiant du participant 1 (ici utilisé comme ip1)
     * @param logU2 identifiant du participant 2 (ici utilisé comme ip2)
     * @return conversationID existant ou nouvellement créé
     * @throws SQLException si la création/lecture échoue
     */
    public int getOrCreateConversation(String logU1, String logU2) throws SQLException {

        String ip1 = logU1;
        String ip2 = logU2;

        // Normaliser l'ordre pour respecter UNIQUE(ip1, ip2)
        if (ip1.compareTo(ip2) > 0) {
            String tmp = ip1;
            ip1 = ip2;
            ip2 = tmp;
        }

        String select = "SELECT conversationID FROM \"Conversations\" WHERE ip1=? AND ip2=?";

        // 1) Chercher si existe
        try (Connection c = openConnection();
             PreparedStatement ps = c.prepareStatement(select)) {

            ps.setString(1, ip1);
            ps.setString(2, ip2);

            var rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("conversationID");
            }
        }

        // 2) Sinon créer
        String insert = "INSERT INTO \"Conversations\"(ip1, ip2) VALUES (?, ?)";
        try (Connection c = openConnection();
             PreparedStatement ps = c.prepareStatement(insert)) {

            ps.setString(1, ip1);
            ps.setString(2, ip2);
            ps.executeUpdate();
        }

        // 3) Re-sélectionner (récupérer l'ID)
        try (Connection c = openConnection();
             PreparedStatement ps = c.prepareStatement(select)) {

            ps.setString(1, ip1);
            ps.setString(2, ip2);

            var rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("conversationID");
            }
        }

        throw new SQLException("Erreur de creation de la conversation");
    }

    /**
     * Insère un message dans la conversation entre userA et userB.
     *
     * @param userA participant A (utilisé comme ip)
     * @param userB participant B (utilisé comme ip)
     * @param senderIP identifiant/IP de l'expéditeur
     * @param content contenu du message
     * @param sentAt timestamp (String) enregistré dans sent_at (ex: ISO-8601)
     * @throws SQLException si l'insertion échoue
     */
    public void insertMessage(String userA, String userB,
                              String senderIP, String content, String sentAt) throws SQLException {

        int convId = getOrCreateConversation(userA, userB);

        String sql = "INSERT INTO \"Messages\"(conversationID, senderIP, contenu, sent_at) VALUES(?, ?, ?, ?)";

        try (Connection c = openConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, convId);
            ps.setString(2, senderIP);
            ps.setString(3, content);
            ps.setString(4, sentAt);
            ps.executeUpdate();
        }
    }

    /**
     * Récupère tous les messages d'une conversation entre userA et userB, triés par date croissante.
     *
     * Format de retour :
     * - Chaque élément de la liste est un tableau String[3] :
     *   [0] = senderIP, [1] = contenu, [2] = sent_at
     *
     * @param userA participant A (utilisé comme ip)
     * @param userB participant B (utilisé comme ip)
     * @return liste des messages (peut être vide si aucune conversation)
     * @throws SQLException si la lecture échoue
     */
    public List<String[]> getMessages(String userA, String userB) throws SQLException {

        String ip1 = userA;
        String ip2 = userB;

        // Normaliser l'ordre pour retrouver la bonne conversation
        if (ip1.compareTo(ip2) > 0) {
            String tmp = ip1;
            ip1 = ip2;
            ip2 = tmp;
        }

        // 1) Récupérer l'ID de conversation
        Integer convId;
        String sqlConv = "SELECT conversationID FROM \"Conversations\" WHERE ip1=? AND ip2=?";

        try (Connection c = openConnection();
             PreparedStatement ps = c.prepareStatement(sqlConv)) {

            ps.setString(1, ip1);
            ps.setString(2, ip2);

            var rs = ps.executeQuery();
            if (!rs.next()) return new ArrayList<>();
            convId = rs.getInt("conversationID");
        }

        // 2) Récupérer les messages
        String sqlMsg =
                "SELECT senderIP, contenu, sent_at FROM \"Messages\" " +
                        "WHERE conversationID=? ORDER BY sent_at ASC";

        List<String[]> res = new ArrayList<>();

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
