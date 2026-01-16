package chatsytem.UI;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * First window: asks for username.
 * Style: minimal & elegant (dark primary button + clean spacing).
 */
public class ViewGetLogin extends JFrame {

    public interface Observer {
        void onLoginSubmitted(String username);
    }

    private final List<Observer> observers = new ArrayList<>();

    public void addObserver(Observer obs) {
        if (obs != null) observers.add(obs);
    }

    // UI
    private final JTextField textFieldUsername = new JTextField(18);
    private final JButton buttonSend = new JButton("Continue");
    private final JLabel labelHint = new JLabel("Choose a short, unique username.");
    private final JLabel labelDateTime = new JLabel(getCurrentDate(), SwingConstants.CENTER);

    // Palette (sobre)
    private static final Color BG = new Color(245, 246, 248);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER = new Color(228, 231, 236);
    private static final Color TEXT_MUTED = new Color(120, 125, 132);

    // Bouton principal (plus foncé / visible)
    private static final Color PRIMARY = new Color(36, 52, 89);        // bleu/gris foncé
    private static final Color PRIMARY_HOVER = new Color(30, 44, 75);  // un peu plus foncé

    public ViewGetLogin(String title) {
        super(title);

        // Look & Feel natif (garde un rendu clean selon l'OS)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        // Names (tests)
        buttonSend.setName("buttonSend");
        textFieldUsername.setName("textFieldUsername");

        buildUI();

        pack();
        setMinimumSize(new Dimension(520, getHeight())); // proche de ta taille, mais propre avec pack()
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        setContentPane(root);

        // ---------- Title ----------
        JLabel labelWelcome = new JLabel("Welcome", SwingConstants.CENTER);
        labelWelcome.setBorder(BorderFactory.createEmptyBorder(16, 16, 10, 16));
        labelWelcome.setFont(labelWelcome.getFont().deriveFont(Font.BOLD, 18f));
        root.add(labelWelcome, BorderLayout.NORTH);

        // ---------- Card ----------
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(8, 16, 10, 16),
                BorderFactory.createCompoundBorder(
                        new RoundedLineBorder(BORDER, 12, 1),
                        BorderFactory.createEmptyBorder(16, 16, 16, 16)
                )
        ));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 6, 6, 6);
        gc.anchor = GridBagConstraints.WEST;
        gc.fill = GridBagConstraints.HORIZONTAL;

        JLabel labelPseudo = new JLabel("Username");
        labelPseudo.setFont(labelPseudo.getFont().deriveFont(Font.PLAIN, 12f));

        textFieldUsername.setFont(textFieldUsername.getFont().deriveFont(Font.PLAIN, 14f));
        textFieldUsername.setBorder(BorderFactory.createCompoundBorder(
                new RoundedLineBorder(new Color(205, 210, 217), 10, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        labelHint.setFont(labelHint.getFont().deriveFont(Font.PLAIN, 11f));
        labelHint.setForeground(TEXT_MUTED);

        stylePrimaryButton(buttonSend);
        buttonSend.setEnabled(false);

        // Row 0
        gc.gridx = 0;
        gc.gridy = 0;
        gc.weightx = 1;
        card.add(labelPseudo, gc);

        // Row 1: input + button
        JPanel row = new JPanel(new GridBagLayout());
        row.setBackground(CARD_BG);

        GridBagConstraints rc = new GridBagConstraints();
        rc.fill = GridBagConstraints.HORIZONTAL;

        rc.gridx = 0;
        rc.weightx = 1;
        row.add(textFieldUsername, rc);

        rc.gridx = 1;
        rc.weightx = 0;
        rc.insets = new Insets(0, 10, 0, 0);
        row.add(buttonSend, rc);

        gc.gridy = 1;
        card.add(row, gc);

        // Row 2: hint
        gc.gridy = 2;
        card.add(labelHint, gc);

        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setBackground(BG);
        centerWrapper.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        centerWrapper.add(card, BorderLayout.CENTER);

        root.add(centerWrapper, BorderLayout.CENTER);

        // ---------- Footer ----------
        labelDateTime.setBorder(BorderFactory.createEmptyBorder(8, 16, 14, 16));
        labelDateTime.setFont(labelDateTime.getFont().deriveFont(Font.PLAIN, 11f));
        labelDateTime.setForeground(new Color(140, 145, 152));
        root.add(labelDateTime, BorderLayout.SOUTH);

        // Actions
        buttonSend.addActionListener(e -> submitLogin());
        getRootPane().setDefaultButton(buttonSend); // Enter => Continue

        textFieldUsername.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refreshSendState(); }
            @Override public void removeUpdate(DocumentEvent e) { refreshSendState(); }
            @Override public void changedUpdate(DocumentEvent e) { refreshSendState(); }
        });
    }

    private void stylePrimaryButton(JButton btn) {
        btn.setFont(btn.getFont().deriveFont(Font.BOLD, 12.5f));
        btn.setForeground(Color.WHITE);
        btn.setBackground(PRIMARY);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        // léger hover (sans “trop”)
        btn.addChangeListener(e -> {
            ButtonModel m = btn.getModel();
            if (!m.isEnabled()) {
                btn.setBackground(new Color(170, 175, 184));
                btn.setForeground(Color.WHITE);
                return;
            }
            btn.setBackground(m.isRollover() ? PRIMARY_HOVER : PRIMARY);
        });
    }

    private void refreshSendState() {
        String pseudo = textFieldUsername.getText() == null ? "" : textFieldUsername.getText().trim();
        buttonSend.setEnabled(!pseudo.isEmpty());
    }

    private void submitLogin() {
        String pseudo = textFieldUsername.getText() == null ? "" : textFieldUsername.getText().trim();
        if (pseudo.isEmpty()) {
            displayErrorPopup("Username cannot be empty.");
            return;
        }
        for (Observer obs : observers) {
            obs.onLoginSubmitted(pseudo);
        }
        textFieldUsername.setText("");
        refreshSendState();
    }

    public void displayErrorPopup(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private static String getCurrentDate() {
        SimpleDateFormat formatter = new SimpleDateFormat("dd MMMMM yyyy", Locale.US);
        return formatter.format(new Date());
    }

    /**
     * Bordure arrondie fine (sans lib externe).
     */
    private static final class RoundedLineBorder extends javax.swing.border.AbstractBorder {
        private final Color color;
        private final int arc;
        private final int thickness;

        RoundedLineBorder(Color color, int arc, int thickness) {
            this.color = color;
            this.arc = arc;
            this.thickness = thickness;
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(thickness, thickness, thickness, thickness);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.left = insets.right = insets.top = insets.bottom = thickness;
            return insets;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(thickness));
                int pad = thickness;
                g2.drawRoundRect(x + pad, y + pad, width - pad * 2 - 1, height - pad * 2 - 1, arc, arc);
            } finally {
                g2.dispose();
            }
        }
    }
}
