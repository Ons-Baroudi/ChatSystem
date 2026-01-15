package chatsytem;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
public class DBinit {
    private static DBinit INSTANCE;

    // getInstance is our unique way to access the Contact
    // we use the word "synchronized" so that no threads call getInstance at the same time
    public static synchronized DBinit getInstance(){
        if(INSTANCE==null){
            INSTANCE=new DBinit();
        }
        return INSTANCE;
    }
    private final Map<String, String> tableSql;
    private List<ModelListener> listeners =new ArrayList<>();

    public DBinit() {
        tableSql = new HashMap<>();

        // 1) USERS (IP = identifiant)
        //state: connected or disconnected à ajouter dans les autres requetes
        //au debut, ils sont tous marqué connected , une fois il se deconnecte et quitte la liste,
        // il n'apparait plus à l'interface graphique mais il est marqué comme disconnected dans la base de données
        tableSql.put("User",
                "CREATE TABLE \"User\" (" +
                        "ip TEXT PRIMARY KEY NOT NULL, " +
                        "login TEXT "+
                        ")");

        // 2) CONVERSATIONS (une conversation unique entre 2 IP triées ip1 < ip2)
        tableSql.put("Conversations",
                "CREATE TABLE \"Conversations\" (" +
                        "conversationID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "ip1 TEXT NOT NULL, " +
                        "ip2 TEXT NOT NULL, " +
                        "created_at DATETIME, " +
                        "UNIQUE(ip1, ip2)" +
                        ")");

        // 3) MESSAGES (clé msg_id auto, conversationID = FK logique)
        tableSql.put("Messages",
                "CREATE TABLE \"Messages\" (" +
                        "msg_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "conversationID INTEGER NOT NULL, " +
                        "senderIP TEXT NOT NULL, " +
                        "contenu TEXT NOT NULL, " +
                        "sent_at DATETIME NOT NULL" +
                        ")");

        // pour charger vite l'historique d'une conversation
       /* tableSql.put("idx_messages_conv_time",
                "CREATE INDEX IF NOT EXISTS idx_messages_conv_time " + "ON \"Messages\"(conversationID, sent_at)");*/
    }
public Map<String, String> getTableSql(){
        return tableSql;
}
    public void connect(String path) {
        File dbFile = new File(path);
        boolean dbExists = dbFile.exists();

        try {
            Class.forName("org.sqlite.JDBC");

            try (Connection c = DriverManager.getConnection("jdbc:sqlite:" + path);
                 Statement stmt = c.createStatement()) {

                c.setAutoCommit(true);

                if (dbExists) {
                    // Vérifie que les tables existent
                    for (String objectName : tableSql.keySet()) {
                        String type = objectName.startsWith("idx_") ? "index" : "table";

                        try (ResultSet rs = stmt.executeQuery(
                                "SELECT name FROM sqlite_master WHERE type='" + type + "' AND name='" + objectName + "'"
                        )) {
                            if (!rs.next()) {
                                notifyListeners(new ModelResponse(false,
                                        "Structure error. Missing " + type + ": " + objectName));
                                System.exit(0);
                            }
                        }
                    }
                } else {

                    for (String objectName : tableSql.keySet()) {
                        stmt.executeUpdate(tableSql.get(objectName));
                    }
                }
            }
        } catch (Exception e) {
            notifyListeners(new ModelResponse(false, e.getMessage()));
            System.exit(0);
        }
    }

    public void addListener(ModelListener l) {
        listeners.add(l);
    }

    private void notifyListeners(ModelResponse resp) {
        for (ModelListener l : listeners) {
            l.callModelResponse(resp);
        }
}}
