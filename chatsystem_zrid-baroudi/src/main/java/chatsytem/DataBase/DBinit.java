package chatsytem.DataBase;

import chatsytem.Model.ModelListener;
import chatsytem.Model.ModelResponse;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Initialisation et vérification (création/migration légère) de la base SQLite.
 *
 * Responsabilités :
 * - Maintenir la liste des requêtes SQL de création des tables et index.
 * - Ouvrir la connexion SQLite via JDBC.
 * - Exécuter les CREATE TABLE / CREATE INDEX (idempotents grâce à IF NOT EXISTS).
 * - Notifier des listeners (pattern observer) du succès/échec.
 *
 * Conception :
 * - Singleton : une instance unique partagée dans l'application.
 * - LinkedHashMap : garantit l'ordre d'exécution (tables puis index) contrairement à HashMap.
 */
public class DBinit {

    /** Instance unique (Singleton). */
    private static DBinit INSTANCE;

    /**
     * Accès à l'instance unique de DBinit.
     * synchronized évite une double initialisation si plusieurs threads appellent getInstance().
     *
     * @return l'instance unique de DBinit
     */
    public static synchronized DBinit getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new DBinit();
        }
        return INSTANCE;
    }

    /**
     * SQL de création des tables, dans un ordre déterministe.
     * Clé = nom logique, valeur = requête SQL.
     */
    private final Map<String, String> tableSql = new LinkedHashMap<>();

    /**
     * SQL de création des index, dans un ordre déterministe.
     * Clé = nom logique, valeur = requête SQL.
     */
    private final Map<String, String> indexSql = new LinkedHashMap<>();

    /** Liste de listeners observant le résultat de l'initialisation DB. */
    private final List<ModelListener> listeners = new ArrayList<>();

    /**
     * Construit l'initialiseur et enregistre toutes les requêtes SQL nécessaires.
     *
     * Note :
     * - On utilise IF NOT EXISTS pour rendre la création "safe" si la DB existe déjà.
     * - On crée les INDEX après les TABLES.
     */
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
                        "UNIQUE(conversationID, senderIP, contenu, sent_at)" +
                        ")");

        // INDEX (après tables)
        indexSql.put("idx_messages_conv_time",
                "CREATE INDEX IF NOT EXISTS idx_messages_conv_time " +
                        "ON \"Messages\"(conversationID, sent_at)");
    }

    /**
     * Connecte/initialise la base SQLite au chemin donné.
     *
     * Comportement :
     * - Si le fichier existe déjà : on exécute quand même les CREATE ... IF NOT EXISTS
     *   pour "valider/migrer" de façon simple (ajout d'objets manquants).
     * - Si le fichier n'existe pas : SQLite le crée lors de la connexion.
     * - Notifie les listeners avec un ModelResponse succès/échec.
     *
     * @param path chemin vers le fichier SQLite (ex: "data/chat.db")
     */
    public void connect(String path) {
        File dbFile = new File(path);
        boolean dbExists = dbFile.exists();

        try {
            // Charge le driver JDBC SQLite
            Class.forName("org.sqlite.JDBC");

            // Ouvre la connexion et exécute les requêtes de setup
            try (Connection c = DriverManager.getConnection("jdbc:sqlite:" + path);
                 Statement stmt = c.createStatement()) {

                // Auto-commit : chaque statement est validé immédiatement
                c.setAutoCommit(true);

                // 1) Créer toutes les TABLES (safe même si elles existent déjà)
                for (String name : tableSql.keySet()) {
                    stmt.executeUpdate(tableSql.get(name));
                }

                // 2) Créer tous les INDEX (safe même s'ils existent déjà)
                for (String name : indexSql.keySet()) {
                    stmt.executeUpdate(indexSql.get(name));
                }

                // 3) Informer l'application du résultat
                if (dbExists) {
                    notifyListeners(new ModelResponse(true, "DB OK (checked/migrated)."));
                } else {
                    notifyListeners(new ModelResponse(true, "DB created successfully."));
                }
            }

        } catch (Exception e) {
            // Erreur d'init DB : on notifie puis on quitte (comportement conservé)
            notifyListeners(new ModelResponse(false, e.getMessage()));
            System.exit(0);
        }
    }

    /**
     * Ajoute un listener (observer) qui sera notifié lors des appels à connect().
     *
     * @param l listener à enregistrer
     */
    public void addListener(ModelListener l) {
        listeners.add(l);
    }

    /**
     * Notifie tous les listeners avec la réponse du modèle.
     *
     * @param resp réponse (succès/échec + message)
     */
    private void notifyListeners(ModelResponse resp) {
        for (ModelListener l : listeners) {
            l.callModelResponse(resp);
        }
    }
}
