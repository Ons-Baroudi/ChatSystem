package chatsytem;

import java.io.File;
import java.sql.*;
import java.util.*;

public class DBinit {
    private static DBinit INSTANCE;

    public static synchronized DBinit getInstance(){
        if(INSTANCE==null){
            INSTANCE=new DBinit();
        }
        return INSTANCE;
    }

    // ⚠️ On sépare TABLES et INDEX pour éviter l’ordre aléatoire du HashMap
    private final Map<String, String> tableSql = new LinkedHashMap<>();
    private final Map<String, String> indexSql = new LinkedHashMap<>();

    private final List<ModelListener> listeners = new ArrayList<>();

    public DBinit() {

        // 1) USERS
        tableSql.put("User",
                "CREATE TABLE IF NOT EXISTS \"User\" (" +
                        "ip TEXT PRIMARY KEY NOT NULL, " +
                        "login TEXT " +
                        ")");

        // 2) CONVERSATIONS
        tableSql.put("Conversations",
                "CREATE TABLE IF NOT EXISTS \"Conversations\" (" +
                        "conversationID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "ip1 TEXT NOT NULL, " +
                        "ip2 TEXT NOT NULL, " +
                        "created_at DATETIME, " +
                        "UNIQUE(ip1, ip2)" +
                        ")");

        // 3) MESSAGES
        tableSql.put("Messages",
                "CREATE TABLE IF NOT EXISTS \"Messages\" (" +
                        "msg_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "conversationID INTEGER NOT NULL, " +
                        "senderIP TEXT NOT NULL, " +
                        "contenu TEXT NOT NULL, " +
                        "sent_at DATETIME NOT NULL, " +
                        "UNIQUE(conversationID, senderIP, contenu, sent_at)" +  // ✅ AJOUT
                        ")");


        // INDEX (après tables)
        indexSql.put("idx_messages_conv_time",
                "CREATE INDEX IF NOT EXISTS idx_messages_conv_time " +
                        "ON \"Messages\"(conversationID, sent_at)");
    }

    public void connect(String path) {
        File dbFile = new File(path);
        boolean dbExists = dbFile.exists();

        try {
            Class.forName("org.sqlite.JDBC");

            try (Connection c = DriverManager.getConnection("jdbc:sqlite:" + path);
                 Statement stmt = c.createStatement()) {

                c.setAutoCommit(true);

                // 1) créer toutes les TABLES (safe même si existent)
                for (String name : tableSql.keySet()) {
                    stmt.executeUpdate(tableSql.get(name));
                }

                // 2) créer tous les INDEX (safe même si existent)
                for (String name : indexSql.keySet()) {
                    stmt.executeUpdate(indexSql.get(name));
                }

                if (dbExists) {
                    notifyListeners(new ModelResponse(true, "DB OK (checked/migrated)."));
                } else {
                    notifyListeners(new ModelResponse(true, "DB created successfully."));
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
    }
}
