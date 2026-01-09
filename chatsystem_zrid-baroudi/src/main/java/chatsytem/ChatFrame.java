package chatsytem;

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
        appendLine("[" +nowTime() + "] "+"[System] " + line);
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
}

