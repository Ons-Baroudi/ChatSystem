package chatsytem.UI;

import chatsytem.DataBase.DBrequetes;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.net.Socket;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Fenêtre Swing d'une conversation 1-to-1.
 *
 * Objectifs :
 * - UI minimaliste (bubbles + barre d'input)
 * - Même protocole réseau qu'avant : HELLO, RENAME, messages, quit
 * - Même stockage BDD : une insertion côté envoi + une insertion côté réception
 * - Ne pas "casser" ta frame : mêmes champs/méthodes publiques, mêmes comportements.
 *
 * Notes d'optimisation :
 * - Centralisation des couleurs/marges (look cohérent)
 * - Une seule méthode de "scroll to bottom"
 * - UI update toujours sur l'EDT (SwingUtilities.invokeLater)
 * - Code mieux séparé : UI / Réseau / DB / Helpers
 */
public class ChatFrame extends JFrame implements AutoCloseable {

    private static final long serialVersionUID = 1L;

    // =========================
    // Constantes (UI + format dates)
    // =========================

    /** Affichage dans les bulles (heure courte). */
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("HH:mm");

    /** Stockage DB (triable). */
    private static final DateTimeFormatter DB_TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Thème minimaliste (couleurs sobres)
    private static final Color BG_APP     = new Color(0xF2F3F5);
    private static final Color BG_HEADER  = Color.WHITE;
    private static final Color FG_MUTED   = new Color(0x6B7280);

    private static final Color BG_ME      = new Color(0x1F2937);
    private static final Color FG_ME      = Color.WHITE;

    private static final Color BG_OTHER   = Color.WHITE;
    private static final Color FG_OTHER   = new Color(0x111927);

    private static final Color ACCENT     = new Color(0x2F6FED);
    private static final Color BORDER_SOFT = new Color(0xD0D3D8);

    private static final int WIDTH = 460;
    private static final int HEIGHT = 560;

    // =========================
    // Réseau
    // =========================

    /** Socket TCP de la conversation (déjà connectée). */
    private final Socket sock;

    /** Streams : ouverts une fois et réutilisés tant que la conversation vit. */
    private DataInputStream din;
    private DataOutputStream dout;

    /** Thread de réception (daemon). */
    private Thread receiverThread;

    /** Pseudo local / distant (volatile: lu/écrit depuis EDT + thread réseau). */
    private volatile String me;
    private volatile String other;

    // =========================
    // DB
    // =========================

    /** Accès DB (peut être null si pas d'historique). */
    private final DBrequetes db;

    // =========================
    // UI
    // =========================

    private final JPanel messagesPanel = new JPanel();
    private final JScrollPane scrollPane;

    private final JTextField input = new JTextField();
    private final JButton sendBtn = new JButton("Send");

    /** Label de header (mis à jour lors d'un HELLO/RENAME). */
    private JLabel headerLabel;

    // =========================
    // Construction
    // =========================

    public ChatFrame(String title, Socket sock, String me, String other, DBrequetes db) {
        super(title);

        this.sock = sock;
        this.me = me;
        this.other = other;
        this.db = db;

        // Messages container
        messagesPanel.setLayout(new BoxLayout(messagesPanel, BoxLayout.Y_AXIS));
        messagesPanel.setBorder(new EmptyBorder(12, 12, 12, 12));
        messagesPanel.setBackground(BG_APP);

        // Scroll
        scrollPane = new JScrollPane(messagesPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        buildUI();
        setupSocketAndStartReceiver();

        // Historique après UI+socket (comme ton code)
        loadHistoryFromDb();
    }

    // =========================
    // Helpers temps / IP
    // =========================

    private String nowDb() {
        return LocalDateTime.now().format(DB_TS);
    }

    private String myIpStr() {
        return sock.getLocalAddress().getHostAddress();
    }

    private String peerIpStr() {
        return sock.getInetAddress().getHostAddress();
    }

    // =========================
    // UI
    // =========================

    /**
     * Construit l'UI (header + zone messages + barre d'input).
     * Gardé minimaliste, mêmes composants et mêmes actions qu'avant.
     */
    private void buildUI() {
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setSize(WIDTH, HEIGHT);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_APP);
        setContentPane(root);

        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(scrollPane, BorderLayout.CENTER);
        root.add(buildInputBar(), BorderLayout.SOUTH);

        // Fermeture propre (envoie quit + ferme streams/socket)
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                sendQuitAndClose();
            }
        });

        refreshHeaderTitle();
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(new EmptyBorder(10, 12, 10, 12));
        header.setBackground(BG_HEADER);

        JLabel title = new JLabel();
        title.setFont(title.getFont().deriveFont(Font.BOLD, 14f));
        header.add(title, BorderLayout.WEST);

        this.headerLabel = title;
        return header;
    }

    private JComponent buildInputBar() {
        JPanel inputBar = new JPanel(new BorderLayout(8, 0));
        inputBar.setBorder(new EmptyBorder(10, 12, 12, 12));
        inputBar.setBackground(BG_APP);

        input.setBackground(Color.WHITE);
        input.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(16, BORDER_SOFT),
                new EmptyBorder(10, 12, 10, 12)
        ));

        // Bouton accent
        sendBtn.setFocusPainted(false);
        sendBtn.setOpaque(true);
        sendBtn.setBackground(ACCENT);
        sendBtn.setForeground(Color.WHITE);
        sendBtn.setBorder(new RoundedBorder(16, ACCENT));

        //  Entrée dans input, ou clic bouton Entrée
        sendBtn.addActionListener(e -> onSend());
        input.addActionListener(e -> onSend());

        inputBar.add(input, BorderLayout.CENTER);
        inputBar.add(sendBtn, BorderLayout.EAST);
        return inputBar;
    }

    /**
     * Met à jour le titre de la fenêtre + header.
     */
    private void refreshHeaderTitle() {
        String txt = "Chat: " + me + " <-> " + (other != null ? other : "…");
        SwingUtilities.invokeLater(() -> {
            if (headerLabel != null) headerLabel.setText(txt);
            setTitle(txt);
        });
    }

    private void scrollToBottom() {
        SwingUtilities.invokeLater(() -> {
            JScrollBar bar = scrollPane.getVerticalScrollBar();
            bar.setValue(bar.getMaximum());
        });
    }

    private void addBubble(String text, boolean sentByMe) {
        addBubbleWithTime(text, sentByMe, LocalDateTime.now().format(TS));
    }

    /**
     * Affiche une bulle.
     * @param timeOrSentAt accepte soit "HH:mm", soit un timestamp DB "yyyy-MM-dd HH:mm:ss"
     */
    private void addBubbleWithTime(String text, boolean sentByMe, String timeOrSentAt) {
        String time = normalizeTime(timeOrSentAt);

        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(4, 2, 4, 2));

        MessageBubble bubble = new MessageBubble(text, time, sentByMe);

        row.add(bubble, sentByMe ? BorderLayout.EAST : BorderLayout.WEST);

        messagesPanel.add(row);
        messagesPanel.add(Box.createVerticalStrut(2));

        messagesPanel.revalidate();
        messagesPanel.repaint();
        scrollToBottom();
    }

    private void addSystemLine(String text) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(6, 2, 6, 2));

        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setForeground(FG_MUTED);
        lbl.setFont(lbl.getFont().deriveFont(Font.PLAIN, 12f));

        row.add(lbl, BorderLayout.CENTER);
        messagesPanel.add(row);

        messagesPanel.revalidate();
        messagesPanel.repaint();
        scrollToBottom();
    }

    private static String normalizeTime(String timeOrSentAt) {
        if (timeOrSentAt == null) return "";

        if (timeOrSentAt.length() >= 16 && timeOrSentAt.charAt(10) == ' ') {
            return timeOrSentAt.substring(11, 16);
        }
        return timeOrSentAt;
    }

                                // =========================
                                // Réseau
                                // =========================

    /**
     * Initialise les streams et démarre le thread de réception.
     */
    private void setupSocketAndStartReceiver() {
        try {
            din = new DataInputStream(sock.getInputStream());
            dout = new DataOutputStream(sock.getOutputStream());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Erreur streams: " + e.getMessage());
            dispose();
            return;
        }

        receiverThread = new Thread(this::receiverLoop, "Receiver-" + me);
        receiverThread.setDaemon(true);
        receiverThread.start();

        // Handshake
        sendRaw("HELLO:" + me);
    }

    private void receiverLoop() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                String message = din.readUTF();
                SwingUtilities.invokeLater(() -> onIncoming(message));
            }
        } catch (EOFException eof) {
            SwingUtilities.invokeLater(() -> addSystemLine("Connexion fermée."));
        } catch (IOException e) {
            SwingUtilities.invokeLater(() -> addSystemLine("Erreur réception: " + e.getMessage()));
        } finally {
            closeQuietly();
        }
    }

    private void sendRaw(String message) {
        try {
            dout.writeUTF(message);
            dout.flush();
        } catch (IOException e) {
            addSystemLine("Erreur envoi: " + e.getMessage());
            sendQuitAndClose();
        }
    }

    /**
     * Envoie "quit" puis ferme proprement (streams + socket + thread + dispose).
     * Important : garde le même comportement que ton original.
     */
    private void sendQuitAndClose() {
        try {
            if (dout != null) {
                dout.writeUTF("quit");
                dout.flush();
            }
        } catch (IOException ignored) {
            // volontaire
        } finally {
            closeQuietly();
            if (receiverThread != null) receiverThread.interrupt();
            dispose();
        }
    }

    private void closeQuietly() {
        try { if (din != null) din.close(); } catch (IOException ignored) {}
        try { if (dout != null) dout.close(); } catch (IOException ignored) {}
        try { if (!sock.isClosed()) sock.close(); } catch (IOException ignored) {}
    }

                                    // =========================
                                    // DB
                                    // =========================

    /**
     * Charge l'historique depuis la DB (si disponible) et le rejoue dans l'UI.
     * Conserve ton format :
     * - m[0] = senderIP
     * - m[1] = contenu
     * - m[2] = sentAt
     */
    private void loadHistoryFromDb() {
        if (db == null) return;

        try {
            List<String[]> hist = db.getMessages(myIpStr(), peerIpStr());
            for (String[] m : hist) {
                String senderIP = m[0];
                String contenu = m[1];
                String sentAt = m[2];

                boolean sentByMe = senderIP != null && senderIP.equals(myIpStr());
                addBubbleWithTime(contenu, sentByMe, sentAt);
            }
        } catch (Exception e) {
            addSystemLine("DB: historique impossible: " + e.getMessage());
        }
    }

    private void insertMessageQuietly(String convA, String convB, String senderIp, String msg, String sentAtDb, boolean received) {
        if (db == null) return;
        try {
            db.insertMessage(convA, convB, senderIp, msg, sentAtDb);
        } catch (SQLException e) {
            // On garde ta règle : ignorer l'unique constraint (si tu as un index unique)
            if (e.getMessage() == null || !e.getMessage().contains("UNIQUE constraint failed")) {
                addSystemLine("DB: insert " + (received ? "recv" : "send") + " failed: " + e.getMessage());
            }
        }
    }

                                        // =========================
                                        // Logique messages
                                        // =========================

    /**
     * Traite un message entrant (appelé sur l'EDT).
     * Conserve les mêmes commandes : HELLO:, RENAME:, quit, sinon message normal.
     */
    private void onIncoming(String message) {
        if (message == null) return;

        if (message.startsWith("HELLO:")) {
            String discovered = message.substring("HELLO:".length()).trim();
            if (!discovered.isEmpty()) {
                other = discovered;
                refreshHeaderTitle();
                addSystemLine("Connecté avec " + other);
            }
            return;
        }
        if (message.startsWith("RENAME:")) {
            String newOther = message.substring("RENAME:".length()).trim();
            if (!newOther.isEmpty()) {
                other = newOther;
                refreshHeaderTitle();
                addSystemLine("L'autre s'appelle maintenant: " + other);
            }
            return;
        }

        if ("quit".equalsIgnoreCase(message)) {
            addSystemLine((other != null ? other : "L'autre") + " a quitté.");
            sendQuitAndClose();
            return;
        }
        insertMessageQuietly(myIpStr(), peerIpStr(), peerIpStr(), message, nowDb(), true);
        addBubble(message, false);
    }

    /**
     * Envoie un message (UI + réseau + DB).
     * Même comportement qu'avant (y compris "quit" tapé dans l'input).
     */
    private void onSend() {
        String msg = input.getText().trim();
        if (msg.isEmpty()) return;

        input.setText("");

        // UI
        addBubble(msg, true);

        // Réseau
        sendRaw(msg);

        // ✅ UNE SEULE insertion : message ENVOYÉ avec senderIP = myIpStr()
        insertMessageQuietly(myIpStr(), peerIpStr(), myIpStr(), msg, nowDb(), false);

        if ("quit".equalsIgnoreCase(msg)) {
            sendQuitAndClose();
        }
    }

    // =========================
    // API appelée de l'extérieur (ChatAPI)
    // =========================

    /**
     * Met à jour le pseudo local affiché dans la fenêtre (sans forcer rename réseau).
     */
    public void updateMyLogin(String newLogin) {
        if (newLogin == null || newLogin.isBlank()) return;
        me = newLogin.trim();
        refreshHeaderTitle();
        addSystemLine("Tu t'appelles maintenant: " + me);
    }

    /**
     * Notifie la fenêtre du changement de pseudo local + envoie RENAME au pair.
     * (inchangé)
     */
    public void notifyMyLoginChanged(String newLogin) {
        updateMyLogin(newLogin);
        sendRaw("RENAME:" + newLogin);
    }

    @Override
    public void close() {
        sendQuitAndClose();
    }

    // =========================
    // Composants UI (bubbles)
    // =========================

    /**
     * Une bulle de message (texte + timestamp).
     * L'UI reste légère : pas de dépendance externe, juste un rendu arrondi.
     */
    private static class MessageBubble extends JPanel {

        /** Largeur max de la bulle (en % du viewport). */
        private static final double MAX_WIDTH_RATIO = 0.68;

        /** Largeur min pour éviter les bulles microscopiques. */
        private static final int MIN_BUBBLE_WIDTH = 140;

        private final BubblePanel bubble;
        private final JTextArea msgArea;

        MessageBubble(String text, String time, boolean sentByMe) {
            super(new BorderLayout());
            setOpaque(false);

            Color bg = sentByMe ? BG_ME : BG_OTHER;
            Color fg = sentByMe ? FG_ME : FG_OTHER;

            bubble = new BubblePanel(bg, 16);
            bubble.setLayout(new BorderLayout(0, 6));
            bubble.setBorder(new EmptyBorder(10, 12, 8, 12));

            msgArea = new JTextArea(text == null ? "" : text);
            msgArea.setEditable(false);
            msgArea.setFocusable(false);
            msgArea.setOpaque(false);
            msgArea.setBorder(null);

            // ✅ wrap propre
            msgArea.setLineWrap(true);
            msgArea.setWrapStyleWord(true);

            msgArea.setForeground(fg);
            msgArea.setFont(msgArea.getFont().deriveFont(Font.PLAIN, 13f));

            JLabel ts = new JLabel(time == null ? "" : time);
            ts.setForeground(sentByMe ? new Color(0xD1D5DB) : FG_MUTED);
            ts.setFont(ts.getFont().deriveFont(Font.PLAIN, 11f));

            JPanel bottom = new JPanel(new BorderLayout());
            bottom.setOpaque(false);
            bottom.add(ts, BorderLayout.EAST);

            bubble.add(msgArea, BorderLayout.CENTER);
            bubble.add(bottom, BorderLayout.SOUTH);

            // Important avec BoxLayout(Y_AXIS): empêcher l'étirement vertical
            bubble.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

            add(bubble, BorderLayout.CENTER);
        }

        /**
         * Calcule une taille propre à chaque layout, selon la largeur du viewport.
         * - largeur <= 68% du viewport
         * - hauteur = hauteur réelle du texte wrappé + timestamp + padding
         */
        @Override
        public void doLayout() {
            int viewportWidth = findViewportWidth();
            int maxBubbleWidth = (int) Math.floor(viewportWidth * MAX_WIDTH_RATIO);
            maxBubbleWidth = Math.max(MIN_BUBBLE_WIDTH, maxBubbleWidth);

            // Largeur disponible pour le texte = largeur bulle - padding horizontal (12+12)
            int textWidth = Math.max(60, maxBubbleWidth - 24);

            // Donne une largeur de wrap au JTextArea, puis récupère sa hauteur préférée réelle
            msgArea.setSize(new Dimension(textWidth, 10));
            Dimension textPref = msgArea.getPreferredSize();

            // On fige la taille de msgArea pour éviter des recalculs étranges
            msgArea.setPreferredSize(new Dimension(textWidth, textPref.height));

            // Force la bulle à prendre juste la taille nécessaire
            Dimension bubblePref = bubble.getPreferredSize();
            bubble.setPreferredSize(new Dimension(
                    Math.min(maxBubbleWidth, bubblePref.width),
                    bubblePref.height
            ));

            // ✅ crucial: ne pas autoriser la bulle à s'étirer en hauteur
            bubble.setMaximumSize(bubble.getPreferredSize());

            super.doLayout();
        }

        private int findViewportWidth() {
            Container p = getParent();
            while (p != null && !(p instanceof JViewport)) p = p.getParent();
            if (p instanceof JViewport vp) return Math.max(1, vp.getWidth());
            return Math.max(1, getWidth());
        }
    }


    /**
     * Panel arrondi (peint un rectangle arrondi avec anti-aliasing).
     */
    private static class BubblePanel extends JPanel {
        private final Color bg;
        private final int radius;

        BubblePanel(Color bg, int radius) {
            this.bg = bg;
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            } finally {
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }

    /**
     * Bordure arrondie minimaliste (pour input + bouton).
     */
    private static class RoundedBorder implements javax.swing.border.Border {
        private final int radius;
        private final Color color;

        RoundedBorder(int radius, Color color) {
            this.radius = radius;
            this.color = color;
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(2, 10, 2, 10);
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            } finally {
                g2.dispose();
            }
        }
    }
}
