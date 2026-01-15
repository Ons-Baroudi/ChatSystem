/*package chatsytem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.Socket;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ChatFrame extends JFrame implements AutoCloseable {

    private static final long serialVersionUID = 1L;

    private static final DateTimeFormatter TS =
            DateTimeFormatter.ofPattern("dd/MM HH:mm:ss");

    private static String nowTime() {
        return LocalDateTime.now().format(TS);
    }

    private final JTextArea textArea = new JTextArea();
    private final JTextField textField = new JTextField();
    private final JButton btnSend = new JButton("Send");

    private final Socket sock;
    private DataInputStream din;
    private DataOutputStream dout;
    private Thread receiverThread;

    private volatile String me;
    private volatile String other; // ✅ no longer final, can be discovered dynamically

    public ChatFrame(String title, Socket sock, String me, String other) {
        super(title);
        this.sock = sock;
        this.me = me;
        this.other = other;

        prepareFrame();
        setupSocketAndStartReceiver();
    }

    private void setupSocketAndStartReceiver() {
        try {
            din = new DataInputStream(sock.getInputStream());
            dout = new DataOutputStream(sock.getOutputStream());

        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erreur streams: " + e.getMessage());
            dispose();
            return;
        }

        // ✅ Start receiver
        receiverThread = new Thread(() -> {
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    String message = din.readUTF(); // blocks
                    onIncoming(message);
                }
            } catch (EOFException eof) {
                appendSystem("Connexion fermée par l'autre côté.");
            } catch (IOException e) {
                appendSystem("Erreur réception: " + e.getMessage());
            } finally {
                closeQuietly();
            }
        }, "ReceiverThread-" + me);

        receiverThread.setDaemon(true);
        receiverThread.start();

        // ✅ Handshake: announce my login
        sendRaw("HELLO:" + me);
    }
    public void updateMyLogin(String newLogin) {
        if (newLogin == null || newLogin.isBlank()) return;
        this.me = newLogin.trim();

        SwingUtilities.invokeLater(() -> {
            String o = (other != null ? other : "Other");
            setTitle("Chat: " + me + " <-> " + o);
        });
    }

    private void prepareFrame() {
        Container content = getContentPane();

        textArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(textArea);

        Box south = Box.createHorizontalBox();
        south.add(textField);
        south.add(btnSend);

        content.add(scrollPane, BorderLayout.CENTER);
        content.add(south, BorderLayout.SOUTH);

        setBounds(100, 100, 360, 360);
        setResizable(false);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        btnSend.addActionListener(new SendHandler());
        textField.addActionListener(new SendHandler());

        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                sendQuitAndClose();
            }
        });
    }

    private void onIncoming(String message) {
        if (message == null) return;

        // ✅ Dynamic login discovery
        if (message.startsWith("HELLO:")) {
            String remote = message.substring("HELLO:".length()).trim();
            if (!remote.isEmpty()) {
                other = remote;
                appendSystem("Connecté avec " + other);
                SwingUtilities.invokeLater(() -> setTitle("Chat: " + me + " <-> " + other));
            }
            return;
        }if (message.startsWith("RENAME:")) {
            String newOther = message.substring("RENAME:".length()).trim();
            if (!newOther.isEmpty()) {
                this.other = newOther;
                SwingUtilities.invokeLater(() -> setTitle("Chat: " + me + " <-> " + other));
                appendSystem("L'autre a changé son login en: " + other);
            }
            return;
        }

        if ("quit".equalsIgnoreCase(message)) {
            appendSystem((other != null ? other : "L'autre") + " a quitté.");
            sendQuitAndClose();
            return;
        }

        appendLine("[" +nowTime() + "] " + (other != null ? other : "Other") + ": " + message);
    }

    private void sendRaw(String message) {
        try {
            if (dout == null) return;
            dout.writeUTF(message);
            dout.flush();
        } catch (IOException e) {
            appendSystem("Erreur envoi: " + e.getMessage());
            sendQuitAndClose();
        }
    }

    private void sendQuitAndClose() {
        try {
            if (dout != null) {
                dout.writeUTF("quit");
                dout.flush();
            }
        } catch (IOException ignored) {
        } finally {
            closeQuietly();
            if (receiverThread != null) receiverThread.interrupt();
            dispose();
        }
    }
    public void notifyMyLoginChanged(String newLogin) {
        // met à jour mon état local
        updateMyLogin(newLogin);

        // informe le distant via TCP (important)
        sendRaw("RENAME:" + newLogin);
    }

    private void closeQuietly() {
        try { if (din != null) din.close(); } catch (IOException ignored) {}
        try { if (dout != null) dout.close(); } catch (IOException ignored) {}
        try { if (sock != null && !sock.isClosed()) sock.close(); } catch (IOException ignored) {}
    }

    private void appendLine(String line) {
        SwingUtilities.invokeLater(() -> {
            textArea.append(line + "\n");
            textArea.setCaretPosition(textArea.getDocument().getLength());
        });
    }

    private void appendSystem(String line) {
        appendLine("[" +nowTime() + "] "+ line);
    }

    @Override
    public void close() {
        sendQuitAndClose();
    }

    class SendHandler implements ActionListener {
        @Override public void actionPerformed(ActionEvent e) {
            String message = textField.getText().trim();
            if (message.isEmpty()) return;

            appendLine("[" +nowTime() + "] "+ me + ": " + message);
            textField.setText("");

            sendRaw(message);

            if ("quit".equalsIgnoreCase(message)) {
                sendQuitAndClose();
            }
        }
    }
}*/
package chatsytem;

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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ChatFrame extends JFrame implements AutoCloseable {

    private static final long serialVersionUID = 1L;

    // Affichage bulle (heure courte)
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("HH:mm");
    // Stockage BDD (triable)
    private static final DateTimeFormatter DB_TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private String nowDb() {
        return LocalDateTime.now().format(DB_TS);
    }

    private String myIpStr() {
        return sock.getLocalAddress().getHostAddress();
    }

    private String peerIpStr() {
        return sock.getInetAddress().getHostAddress();
    }

    // ---- Networking ----
    private final Socket sock;
    private DataInputStream din;
    private DataOutputStream dout;
    private Thread receiverThread;

    private volatile String me;
    private volatile String other;

    // ---- UI ----
    private final JPanel messagesPanel = new JPanel();
    private final JScrollPane scrollPane;

    private final JTextField input = new JTextField();
    private final JButton sendBtn = new JButton("Send");

    private final DBrequetes db;

    private JLabel headerLabel;

    public ChatFrame(String title, Socket sock, String me, String other, DBrequetes db) {
        super(title);
        this.sock = sock;
        this.me = me;
        this.other = other;
        this.db = db;

        // Messages container (vertical)
        messagesPanel.setLayout(new BoxLayout(messagesPanel, BoxLayout.Y_AXIS));
        messagesPanel.setBorder(new EmptyBorder(12, 12, 12, 12));
        messagesPanel.setBackground(new Color(0xF2F3F5)); // fond clair style messenger

        scrollPane = new JScrollPane(messagesPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        buildUI();
        setupSocketAndStartReceiver();

        // ✅ Charger historique après init UI + socket
        loadHistoryFromDb();
    }

    // ---------- UI ----------
    private void buildUI() {
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setSize(460, 560);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(0xF2F3F5));
        setContentPane(root);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(new EmptyBorder(10, 12, 10, 12));
        header.setBackground(Color.WHITE);

        JLabel title = new JLabel();
        title.setFont(title.getFont().deriveFont(Font.BOLD, 14f));
        title.setText("Chat: " + me + " <-> " + (other != null ? other : "…"));
        header.add(title, BorderLayout.WEST);

        root.add(header, BorderLayout.NORTH);
        root.add(scrollPane, BorderLayout.CENTER);

        // Input bar
        JPanel inputBar = new JPanel(new BorderLayout(8, 0));
        inputBar.setBorder(new EmptyBorder(10, 12, 12, 12));
        inputBar.setBackground(new Color(0xF2F3F5));

        input.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(16, new Color(0xD0D3D8)),
                new EmptyBorder(10, 12, 10, 12)
        ));
        input.setBackground(Color.WHITE);

        sendBtn.setFocusPainted(false);
        sendBtn.setBorder(new RoundedBorder(16, new Color(0x2F6FED)));
        sendBtn.setBackground(new Color(0x2F6FED));
        sendBtn.setForeground(Color.WHITE);
        sendBtn.setOpaque(true);

        inputBar.add(input, BorderLayout.CENTER);
        inputBar.add(sendBtn, BorderLayout.EAST);

        root.add(inputBar, BorderLayout.SOUTH);

        // Actions
        sendBtn.addActionListener(e -> onSend());
        input.addActionListener(e -> onSend());

        // window close -> quit
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                sendQuitAndClose();
            }
        });

        // keep header label updated
        this.headerLabel = title;
        refreshHeaderTitle();
    }

    private void refreshHeaderTitle() {
        if (headerLabel == null) return;
        SwingUtilities.invokeLater(() -> headerLabel.setText("Chat: " + me + " <-> " + (other != null ? other : "…")));
        SwingUtilities.invokeLater(() -> setTitle("Chat: " + me + " <-> " + (other != null ? other : "…")));
    }

    private void addBubble(String text, boolean sentByMe) {
        String time = LocalDateTime.now().format(TS);
        addBubbleWithTime(text, sentByMe, time);
    }

    // ✅ Pour l'historique : time est déjà la chaîne à afficher (HH:mm) ou on extrait depuis sent_at
    private void addBubbleWithTime(String text, boolean sentByMe, String timeOrSentAt) {

        // si on reçoit un sent_at complet (yyyy-MM-dd HH:mm:ss), on affiche HH:mm
        String time = timeOrSentAt;
        if (timeOrSentAt != null && timeOrSentAt.length() >= 16) {
            // "yyyy-MM-dd HH:mm:ss" => "HH:mm" à partir de l'index 11
            time = timeOrSentAt.substring(11, 16);
        }

        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(4, 2, 4, 2));

        MessageBubble bubble = new MessageBubble(text, time, sentByMe);

        if (sentByMe) row.add(bubble, BorderLayout.EAST);
        else row.add(bubble, BorderLayout.WEST);

        messagesPanel.add(row);
        messagesPanel.add(Box.createVerticalStrut(2));

        messagesPanel.revalidate();
        messagesPanel.repaint();

        SwingUtilities.invokeLater(() -> {
            JScrollBar bar = scrollPane.getVerticalScrollBar();
            bar.setValue(bar.getMaximum());
        });
    }

    private void addSystemLine(String text) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(6, 2, 6, 2));

        JLabel lbl = new JLabel(text);
        lbl.setForeground(new Color(0x6B7280));
        lbl.setFont(lbl.getFont().deriveFont(Font.PLAIN, 12f));
        lbl.setHorizontalAlignment(SwingConstants.CENTER);

        row.add(lbl, BorderLayout.CENTER);
        messagesPanel.add(row);
        messagesPanel.revalidate();
        messagesPanel.repaint();

        SwingUtilities.invokeLater(() -> {
            JScrollBar bar = scrollPane.getVerticalScrollBar();
            bar.setValue(bar.getMaximum());
        });
    }

    // ---------- Networking ----------
    private void setupSocketAndStartReceiver() {
        try {
            din = new DataInputStream(sock.getInputStream());
            dout = new DataOutputStream(sock.getOutputStream());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Erreur streams: " + e.getMessage());
            dispose();
            return;
        }

        receiverThread = new Thread(() -> {
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    String message = din.readUTF();
                    SwingUtilities.invokeLater(() -> onIncoming(message));

                }
            } catch (EOFException eof) {
                addSystemLine("Connexion fermée.");
            } catch (IOException e) {
                addSystemLine("Erreur réception: " + e.getMessage());
            } finally {
                closeQuietly();
            }
        }, "Receiver-" + me);

        receiverThread.setDaemon(true);
        receiverThread.start();

        // handshake
        sendRaw("HELLO:" + me);

        if (other != null) {
            addSystemLine("Connecté avec " + other);
        }
    }

    // ✅ Chargement historique depuis la BDD
    private void loadHistoryFromDb() {
        if (db == null) return;

        try {
            java.util.List<String[]> hist = db.getMessages(myIpStr(), peerIpStr());

            for (String[] m : hist) {
                String senderIP = m[0];
                String contenu  = m[1];
                String sentAt   = m[2];

                boolean sentByMe = senderIP != null && senderIP.equals(myIpStr());
                addBubbleWithTime(contenu, sentByMe, sentAt);
            }
        } catch (Exception e) {
            addSystemLine("DB: historique impossible: " + e.getMessage());
        }
    }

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

        // ✅ BDD: sauvegarder message reçu
        try {
            if (db != null) {
                db.insertMessage(myIpStr(), peerIpStr(), peerIpStr(), message, nowDb());
            }
        } catch (Exception e) {
            addSystemLine("DB: insert recv failed: " + e.getMessage());
        }

        addBubble(message, false);
    }

    private void onSend() {
        String msg = input.getText().trim();
        if (msg.isEmpty()) return;

        input.setText("");
        addBubble(msg, true);
        sendRaw(msg);

        // ✅ BDD: sauvegarder message envoyé
        try {
            if (db != null) {
                db.insertMessage(myIpStr(), peerIpStr(), myIpStr(), msg, nowDb());
            }
        } catch (Exception e) {
            addSystemLine("DB: insert send failed: " + e.getMessage());
        }

        if ("quit".equalsIgnoreCase(msg)) {
            sendQuitAndClose();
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

    private void sendQuitAndClose() {
        try {
            if (dout != null) {
                dout.writeUTF("quit");
                dout.flush();
            }
        } catch (IOException ignored) {
        } finally {
            closeQuietly();
            if (receiverThread != null) receiverThread.interrupt();
            dispose();
        }
    }

    private void closeQuietly() {
        try { if (din != null) din.close(); } catch (IOException ignored) {}
        try { if (dout != null) dout.close(); } catch (IOException ignored) {}
        try { if (sock != null && !sock.isClosed()) sock.close(); } catch (IOException ignored) {}
    }

    // appelé par ChatAPI quand TU changes ton login (header local)
    public void updateMyLogin(String newLogin) {
        if (newLogin == null || newLogin.isBlank()) return;
        me = newLogin.trim();
        refreshHeaderTitle();
        addSystemLine("Tu t'appelles maintenant: " + me);
    }

    // appelé par ChatAPI quand TU changes ton login (et on prévient l'autre)
    public void notifyMyLoginChanged(String newLogin) {
        updateMyLogin(newLogin);
        sendRaw("RENAME:" + newLogin);
    }

    @Override
    public void close() {
        sendQuitAndClose();
    }

    // ---------- Components ----------
    /** Bulle message (fond + wrap + heure) */
    private static class MessageBubble extends JPanel {
        MessageBubble(String text, String time, boolean sentByMe) {
            super(new BorderLayout());
            setOpaque(false);

            Color bg = sentByMe ? new Color(0x1F2937) : Color.WHITE; // foncé vs clair
            Color fg = sentByMe ? Color.WHITE : new Color(0x111927);

            BubblePanel bubble = new BubblePanel(bg, 16);
            bubble.setLayout(new BorderLayout());
            bubble.setBorder(new EmptyBorder(10, 12, 8, 12));

            JLabel msg = new JLabel(toHtml(text));
            msg.setForeground(fg);
            msg.setFont(msg.getFont().deriveFont(Font.PLAIN, 13f));

            JLabel ts = new JLabel(time);
            ts.setForeground(sentByMe ? new Color(0xD1D5DB) : new Color(0x6B7280));
            ts.setFont(ts.getFont().deriveFont(Font.PLAIN, 11f));

            JPanel bottom = new JPanel(new BorderLayout());
            bottom.setOpaque(false);
            bottom.add(ts, BorderLayout.EAST);

            bubble.add(msg, BorderLayout.CENTER);
            bubble.add(bottom, BorderLayout.SOUTH);

            bubble.setMaximumSize(new Dimension(100, Integer.MAX_VALUE));

            add(bubble, BorderLayout.CENTER);
        }

        private static String toHtml(String s) {
            String safe = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
            safe = safe.replace("\n", "<br/>");
            return "<html><div style='width:260px;'>" + safe + "</div></html>";
        }
    }

    /** Panel arrondi */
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
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            g2.setColor(bg);
            g2.fillRoundRect(0, 0, w, h, radius, radius);

            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Bordure arrondie simple */
    private static class RoundedBorder implements javax.swing.border.Border {
        private final int radius;
        private final Color color;

        RoundedBorder(int radius, Color color) {
            this.radius = radius;
            this.color = color;
        }

        @Override public Insets getBorderInsets(Component c) {
            return new Insets(2, 10, 2, 10);
        }

        @Override public boolean isBorderOpaque() {
            return false;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2.dispose();
        }
    }
}
