package chatsytem.UI;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/**
 * Fenêtre principale : liste des utilisateurs + infos utilisateur.
 */
public class MainView extends JFrame implements Runnable {

    public interface Observer {
        void onInitiateConnection(String username);
        void onChangeUsername(String newUsername);
    }

    private final List<Observer> observers = new ArrayList<>();

    public void addObserver(Observer obs) {
        observers.add(obs);
    }

    // === UI Components ===
    private final JTextField textFieldUsername = new JTextField();
    private JButton buttonModify;
    private final JTextField textFieldResearch;

    private JPanel westPanel;
    private JPanel westPanel1;
    private JPanel westPanel2;
    private JPanel buttonPanel;

    // === Icône verte :CONNECTÉE ===
    private ImageIcon userIcon; // Une seule icône verte
    private boolean iconLoaded = true;

    private String currentUsername;

    // === Palette UI ===
    private static final Color BG_APP = new Color(245, 246, 248);
    private static final int WEST_PANEL_WIDTH = 250;
    private static final int USER_BUTTON_HEIGHT = 40;

    public MainView(String title, String currentUsername) {
        setTitle(title);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(600, 500);
        setLocationRelativeTo(null);
        setResizable(false);

        this.currentUsername = currentUsername;

        // Chargement de l'icône verte
        this.userIcon = loadUserIcon();

        // Construction des panneaux
        this.textFieldResearch = createSearchField();
        this.westPanel1 = buildWestPanel1();
        this.westPanel2 = buildWestPanel2();
        this.westPanel = buildWestPanel();
    }

    /**
     * Charge l'icône verte depuis resources.
     */
    private ImageIcon loadUserIcon() {
        try {
            URL url = getClass().getResource("/network-icon1.png");
            if (url == null) {
                throw new IOException("Resource not found: /network-icon1.png");
            }
            Image img = ImageIO.read(url);
            return new ImageIcon(img.getScaledInstance(20, 20, Image.SCALE_SMOOTH));
        } catch (IOException e) {
            System.err.println("⚠️ Error loading icon: " + e.getMessage());
            iconLoaded = false;
            return null;
        }
    }

    /**
     * Crée le champ de recherche manuelle avec placeholder.
     */
    private JTextField createSearchField() {
        JTextField field = new JTextField("Manual research");
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        field.setAlignmentX(Component.CENTER_ALIGNMENT);
        field.setForeground(Color.GRAY);
        field.setName("textFieldResearch");

        field.addFocusListener(new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
                if ("Manual research".equals(field.getText())) {
                    field.setText("");
                    field.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (field.getText().trim().isEmpty()) {
                    field.setText("Manual research");
                    field.setForeground(Color.GRAY);
                }
            }
        });

        return field;
    }

    /**
     * Panneau OUEST haut : recherche + label "Online Users".
     */
    private JPanel buildWestPanel1() {
        JButton buttonSearch = new JButton("Research");
        buttonSearch.setFont(new Font("Arial", Font.PLAIN, 16));
        buttonSearch.setAlignmentX(Component.CENTER_ALIGNMENT);
        buttonSearch.setName("buttonSearch");
        buttonSearch.addActionListener(e -> {
            String target = textFieldResearch.getText().trim();
            if (!target.isEmpty() && !"Manual research".equals(target)) {
                for (Observer obs : observers) {
                    obs.onInitiateConnection(target);
                }
                textFieldResearch.setText("");
            }
        });

        JSeparator separator = new JSeparator(SwingConstants.HORIZONTAL);
        separator.setPreferredSize(new Dimension(150, 1));
        separator.setMaximumSize(new Dimension(150, 1));

        JLabel labelOnlineUsers = new JLabel("Online Users");
        labelOnlineUsers.setFont(labelOnlineUsers.getFont().deriveFont(Font.BOLD, 13f));
        labelOnlineUsers.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BG_APP);
        panel.add(textFieldResearch);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(buttonSearch);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(separator);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(labelOnlineUsers);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        return panel;
    }

    /**
     * Panneau OUEST bas : liste scrollable des utilisateurs.
     */
    private JPanel buildWestPanel2() {
        buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        buttonPanel.setBackground(BG_APP);

        JLabel labelPleaseWait = new JLabel("Please wait...");
        labelPleaseWait.setAlignmentX(Component.CENTER_ALIGNMENT);

        buttonPanel.add(Box.createVerticalGlue());
        buttonPanel.add(labelPleaseWait);
        buttonPanel.add(Box.createVerticalGlue());

        JScrollPane scrollPane = new JScrollPane(buttonPanel);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_APP);
        panel.add(scrollPane);

        return panel;
    }

    /**
     * Panneau OUEST complet (haut + bas).
     */
    private JPanel buildWestPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setPreferredSize(new Dimension(WEST_PANEL_WIDTH, getHeight()));
        panel.setMaximumSize(new Dimension(WEST_PANEL_WIDTH, getHeight()));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.setBackground(BG_APP);
        panel.add(westPanel1);
        panel.add(westPanel2);
        return panel;
    }

    /**
     * Panneau CENTRAL : infos utilisateur + bouton changement pseudo.
     */
    private JPanel initUserInfoPanel() {
        JLabel labelUsername = new JLabel("Username:");

        textFieldUsername.setMaximumSize(new Dimension(200, 40));
        textFieldUsername.setEditable(false);
        textFieldUsername.setName("textFieldUsername");

        buttonModify = new JButton("Change username");
        buttonModify.setName("buttonModify");
        buttonModify.addActionListener(e -> {
            String oldPseudo = this.currentUsername;

            if ("Change username".equals(buttonModify.getText())) {
                textFieldUsername.setEditable(true);
                buttonModify.setText("Save");
            } else {
                String newPseudo = textFieldUsername.getText().trim();

                if (!newPseudo.equals(oldPseudo)) {
                    for (Observer obs : observers) {
                        obs.onChangeUsername(newPseudo);
                    }
                } else {
                    setTextFieldUsername(this.currentUsername);
                }

                textFieldUsername.setEditable(false);
                buttonModify.setText("Change username");
            }
        });

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(210, 210, 210));

        panel.add(Box.createVerticalGlue());
        panel.add(labelUsername);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        labelUsername.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(textFieldUsername);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        textFieldUsername.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(buttonModify);
        buttonModify.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(Box.createVerticalGlue());
        return panel;
    }

    /**
     * Rafraîchit la liste des utilisateurs.
     * Note : busyUsers n'est plus utilisé (on garde juste pour compatibilité).
     */
    public void refreshUserList(List<String> usernames, String currentUsername, List<String> busyUsers) {
        SwingUtilities.invokeLater(() -> {
            westPanel2.removeAll();

            buttonPanel = new JPanel();
            buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
            buttonPanel.setBackground(BG_APP);

            int connectedUsersNumber = 0;

            for (String pseudo : usernames) {
                if (pseudo == null || pseudo.equals(currentUsername)) continue;

                JButton buttonUser;
                if (iconLoaded && userIcon != null) {
                    buttonUser = new JButton(pseudo, userIcon);
                } else {
                    buttonUser = new JButton(pseudo);
                }

                buttonUser.setName("buttonUserConnected" + connectedUsersNumber);
                buttonUser.setHorizontalAlignment(SwingConstants.LEFT);
                buttonUser.setMaximumSize(new Dimension(Integer.MAX_VALUE, USER_BUTTON_HEIGHT));
                buttonUser.setBackground(BG_APP);
                buttonUser.setFocusPainted(false);
                buttonUser.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

                buttonUser.addActionListener(e -> {
                    buttonUser.setEnabled(false);
                    for (Observer obs : observers) {
                        obs.onInitiateConnection(pseudo);
                    }
                });

                if (busyUsers != null && busyUsers.contains(pseudo)) {
                    buttonUser.setEnabled(false);
                }

                buttonPanel.add(buttonUser);
                connectedUsersNumber++;
            }

            if (connectedUsersNumber == 0) {
                JLabel labelNoUsers = new JLabel("No users connected.");
                labelNoUsers.setAlignmentX(Component.CENTER_ALIGNMENT);

                buttonPanel.add(Box.createVerticalGlue());
                buttonPanel.add(labelNoUsers);
                buttonPanel.add(Box.createVerticalGlue());
            }

            JScrollPane scrollPane = new JScrollPane(buttonPanel);
            scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
            scrollPane.setBorder(BorderFactory.createEmptyBorder());
            scrollPane.getVerticalScrollBar().setUnitIncrement(16);

            westPanel2.add(scrollPane);
            westPanel2.revalidate();
            westPanel2.repaint();
        });
    }

    public void setTextFieldUsername(String username) {
        this.currentUsername = username;
        this.textFieldUsername.setText(username);
    }

    public void displayErrorPopup(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public void displayInformationPopup(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Info", JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void run() {
        setLayout(new BorderLayout());
        add(westPanel, BorderLayout.WEST);
        add(initUserInfoPanel(), BorderLayout.CENTER);

        setVisible(true);
        revalidate();
    }
}
