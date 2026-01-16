package chatsytem.Service;

import chatsytem.DataBase.DBrequetes;
import chatsytem.UI.ChatFrame;

import javax.swing.SwingUtilities;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * API de gestion des conversations (côté UI) :
 * ouvre, réutilise et synchronise les fenêtres de chat (Swing) associées à des pairs distants.
 *
 * Responsabilités :
 * - Ouvrir une discussion sortante vers un utilisateur (via ContactList -> TCP socket)
 * - Accepter une discussion entrante (socket déjà ouverte côté serveur TCP)
 * - Garantir l'unicité : une seule fenêtre de chat par pair (clé = IP distante)
 * - Éviter les courses (race conditions) entre ouverture sortante et connexion entrante
 * - Propager les changements de pseudo local aux fenêtres déjà ouvertes
 *
 * Choix de conception (static / final / volatile) :
 * - {@code db} est {@code final} : dépendance injectée, stable, non réassignée après construction.
 * - {@code framesByPeerIp} est {@code final} : la référence de la map ne change pas, mais son contenu est mutable.
 * - {@code pendingPeers} est {@code final} : même logique ; sert de verrou logique léger (état "ouverture en cours").
 * - {@code myLogin} est {@code volatile} : lu/écrit depuis plusieurs threads (thread TCP entrant + EDT Swing + thread appelant),
 *   et on veut une visibilité immédiate des mises à jour entre threads (sans synchronisation lourde).
 */
public class ChatAPI {

    // =========================
    // État utilisateur / dépendances
    // =========================

    /**
     * Pseudo courant de l'utilisateur local.
     *
     * Choix: {@code volatile} car cette valeur peut être modifiée (rename) et lue
     * depuis des threads différents (EDT Swing + thread réseau).
     * On veut garantir la visibilité des mises à jour sans imposer un verrou global.
     */
    private volatile String myLogin;

    /**
     * Accès aux requêtes DB pour l'historique/conversations.
     *
     * Choix: {@code final} car dépendance fournie au constructeur et non réassignée,
     * ce qui clarifie le cycle de vie et évite les bugs de réinitialisation.
     */
    private final DBrequetes db;

    // =========================
    // Gestion des fenêtres (par IP distante)
    // =========================

    /**
     * Fenêtres de chat ouvertes, indexées par IP distante.
     *
     * Choix: {@code final} (référence stable) + {@link ConcurrentHashMap} car accès concurrent :
     * - l'UI (EDT Swing) peut créer/fermer des frames
     * - le réseau (thread TCP entrant) peut déclencher onIncomingChat()
     */
    private final Map<String, ChatFrame> framesByPeerIp = new ConcurrentHashMap<>();

    /**
     * Ensemble logique des pairs "en cours d'ouverture" (sortant) pour éviter une course :
     * l'utilisateur clique "openChat" et, avant qu'on enregistre la frame, une connexion entrante
     * arrive depuis le même peer -> risque de double fenêtre.
     *
     * Implémentation actuelle : map peerIp -> true.
     * (Note: un {@code Set<String>} concurrent serait aussi adapté, mais ton choix fonctionne.)
     */
    private final Map<String, Boolean> pendingPeers = new ConcurrentHashMap<>();

    // =========================
    // Construction
    // =========================

    /**
     * Construit l'API de chat.
     *
     * @param myLogin pseudo initial de l'utilisateur local
     * @param db accès DB utilisé par les fenêtres de chat
     */
    public ChatAPI(String myLogin, DBrequetes db) {
        this.myLogin = myLogin;
        this.db = db;
    }

    // =========================
    // Synchronisation du pseudo local
    // =========================

    /**
     * Met à jour le pseudo local et notifie toutes les fenêtres existantes.
     *
     * Règles :
     * - ignore une valeur null/vide
     * - trim() pour normaliser l'affichage
     * - nettoie les frames non valides (null ou non "displayable")
     *
     * @param myLogin nouveau pseudo
     */
    public void setMyLogin(String myLogin) {
        if (myLogin == null || myLogin.isBlank()) return;

        this.myLogin = myLogin.trim();

        // Notifie les fenêtres actives (si l'UI est toujours affichable)
        for (ChatFrame f : framesByPeerIp.values()) {
            if (f != null && f.isDisplayable()) {
                f.notifyMyLoginChanged(this.myLogin);
            }
        }

        // Nettoyage opportuniste : supprime les entrées mortes
        framesByPeerIp.entrySet().removeIf(e -> e.getValue() == null || !e.getValue().isDisplayable());
    }

    // =========================
    // Ouverture sortante
    // =========================

    /**
     * Ouvre (ou focus) une fenêtre de chat vers un utilisateur cible.
     *
     * Étapes :
     * - Résout l'IP + port TCP via ContactList (à partir du login)
     * - Si une frame existe déjà pour cette IP : focus et retour
     * - Marque le peer comme "pending" AVANT la connexion TCP (anti double-fenêtre)
     * - Ouvre une socket TCP sortante
     * - Crée la fenêtre Swing sur l'EDT, enregistre la frame, puis affiche
     *
     * Concurrence :
     * - {@code pendingPeers} empêche qu'une connexion entrante simultanée crée une 2e fenêtre.
     *
     * @param targetLogin pseudo de la cible
     * @throws Exception si l'utilisateur n'existe pas ou si la socket ne peut pas être ouverte
     */
    public void openChatWith(String targetLogin) throws Exception {
        InetAddress ip = ContactList.getInstance().getIp(targetLogin);
        Integer port = ContactList.getInstance().getTCPport(targetLogin);

        if (ip == null || port == null) {
            throw new IllegalArgumentException("User not found: " + targetLogin);
        }

        String peerIp = ip.getHostAddress();

        // Si déjà ouvert : focus (UI thread)
        ChatFrame existing = framesByPeerIp.get(peerIp);
        if (existing != null && existing.isDisplayable()) {
            SwingUtilities.invokeLater(() -> {
                existing.toFront();
                existing.requestFocus();
            });
            return;
        }

        // Marque l'ouverture "en cours" avant d'ouvrir la socket (anti race condition)
        pendingPeers.put(peerIp, true);

        Socket sock = null;
        try {
            sock = new Socket(peerIp, port);

            Socket finalSock = sock;
            SwingUtilities.invokeLater(() -> {
                ChatFrame frame = new ChatFrame(
                        "Chat : " + myLogin + " -> " + targetLogin,
                        finalSock,
                        myLogin,
                        targetLogin,
                        db
                );
                registerFrame(peerIp, frame);
                pendingPeers.remove(peerIp);
                frame.setVisible(true);
            });

        } catch (Exception e) {
            pendingPeers.remove(peerIp);
            if (sock != null) {
                try {
                    sock.close();
                } catch (IOException ignored) {
                    // volontaire : on préfère remonter l'exception principale
                }
            }
            throw e;
        }
    }

    // =========================
    // Connexion entrante
    // =========================

    /**
     * Traite une connexion entrante (socket acceptée côté serveur TCP).
     *
     * Règles :
     * - Si une discussion existe déjà pour cette IP, ou si une ouverture sortante est "pending" :
     *   on refuse la nouvelle socket (close) et, si possible, on focus la fenêtre existante.
     * - Sinon, on crée une nouvelle fenêtre Swing sur l'EDT et on l'enregistre.
     *
     * @param sock socket entrante déjà connectée
     */
    public void onIncomingChat(Socket sock) {
        String peerIp = sock.getInetAddress().getHostAddress();

        ChatFrame existing = framesByPeerIp.get(peerIp);
        if ((existing != null && existing.isDisplayable()) || pendingPeers.containsKey(peerIp)) {
            try {
                sock.close();
            } catch (IOException ignored) {
                // no-op
            }

            if (existing != null) {
                SwingUtilities.invokeLater(() -> {
                    existing.toFront();
                    existing.requestFocus();
                });
            }
            return;
        }

        SwingUtilities.invokeLater(() -> {
            ChatFrame frame = new ChatFrame("Incoming chat", sock, myLogin, null, db);
            registerFrame(peerIp, frame);
            frame.setVisible(true);
        });
    }

    // =========================
    // Utilitaires internes
    // =========================

    /**
     * Enregistre une fenêtre de chat pour une IP distante et installe un listener de fermeture
     * afin de nettoyer {@code framesByPeerIp}.
     *
     * Choix: {@code private} car méthode interne ; elle encapsule la politique d'enregistrement
     * et de nettoyage (DRY).
     *
     * @param peerIp IP distante (clé)
     * @param frame fenêtre Swing associée
     */
    private void registerFrame(String peerIp, ChatFrame frame) {
        framesByPeerIp.put(peerIp, frame);

        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                framesByPeerIp.remove(peerIp, frame);
            }

            @Override
            public void windowClosing(WindowEvent e) {
                framesByPeerIp.remove(peerIp, frame);
            }
        });
    }
}
