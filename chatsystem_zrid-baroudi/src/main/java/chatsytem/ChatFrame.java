package chatsytem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.Socket;
/*
public class ChatFrame extends JFrame implements AutoCloseable {

    private static final long serialVersionUID = 1L;

    private final JTextArea textArea = new JTextArea();
    private final JTextField textField = new JTextField();
    private final JButton btnSend = new JButton("Send");

    private final Socket sock;
    private DataInputStream din;
    private DataOutputStream dout;
    private Thread receiverThread;

    private final String me;
    private volatile String other;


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

        receiverThread = new Thread(() -> {
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    String message = din.readUTF(); // bloque jusqu'à réception
                    onIncoming(message);
                }
            } catch (EOFException eof) {
                appendSystem("Connexion fermée par l'autre côté.");
            } catch (IOException e) {
                appendSystem("Erreur réception: " + e.getMessage());
            } finally {
                closeQuietly();
            }
        }, "ReceiverThread");

        receiverThread.start();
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
        /*on doit ajouter l'agrandissment de l'agnet et la reduction de la fenetre et la fermeture)*/
        /*le bouton fermé, declenche une action de leave qui arre^te le thread*/
      /*  setResizable(false);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        btnSend.addActionListener(new SendHandler());
        textField.addActionListener(new SendHandler()); // Enter pour envoyer à mentionner dans le readme
//Ce code détecte UNIQUEMENT quand TOI (l’utilisateur local) fermes TA fenêtre de discussion.
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                sendQuitAndClose();
            }
        });
    }

    private void onIncoming(String message) {
        if ("quit".equalsIgnoreCase(message)) {
            appendSystem(other + " a quitté.");
            sendQuitAndClose(); // fermeture symétrique
            return;
        }
        appendLine(other + ": " + message);
    }

    private void sendMessage(String message) {
        try {
            dout.writeUTF(message);
            dout.flush();
        } catch (IOException e) {
            appendSystem("Erreur envoi: " + e.getMessage());
            //à reviser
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

    private void appendLine(String line) {
        SwingUtilities.invokeLater(() -> {
            textArea.append(line + "\n");
            textArea.setCaretPosition(textArea.getDocument().getLength());
        });
    }

    private void appendSystem(String line) {
        appendLine("[System] " + line);
    }

    @Override
    public void close() throws Exception {

    }

    class SendHandler implements ActionListener {
        @Override public void actionPerformed(ActionEvent e) {
            String message = textField.getText().trim();
            if (message.isEmpty()) return;

            appendLine(me + ": " + message);
            textField.setText("");
            sendMessage(message);

            if ("quit".equalsIgnoreCase(message)) {
                // l'autre va recevoir quit, mais toi tu peux fermer direct
                sendQuitAndClose();
            }
        }
    }
}*/

public class ChatFrame extends JFrame implements AutoCloseable {

    private static final long serialVersionUID = 1L;

    private final JTextArea textArea = new JTextArea();
    private final JTextField textField = new JTextField();
    private final JButton btnSend = new JButton("Send");

    private final Socket sock;
    private DataInputStream din;
    private DataOutputStream dout;
    private Thread receiverThread;

    private final String me;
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
        }

        if ("quit".equalsIgnoreCase(message)) {
            appendSystem((other != null ? other : "L'autre") + " a quitté.");
            sendQuitAndClose();
            return;
        }

        appendLine((other != null ? other : "Other") + ": " + message);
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
        appendLine("[System] " + line);
    }

    @Override
    public void close() {
        sendQuitAndClose();
    }

    class SendHandler implements ActionListener {
        @Override public void actionPerformed(ActionEvent e) {
            String message = textField.getText().trim();
            if (message.isEmpty()) return;

            appendLine(me + ": " + message);
            textField.setText("");

            sendRaw(message);

            if ("quit".equalsIgnoreCase(message)) {
                sendQuitAndClose();
            }
        }
    }
}

