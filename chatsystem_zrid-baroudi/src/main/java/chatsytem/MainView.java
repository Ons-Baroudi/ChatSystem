
package chatsytem;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MainView extends JFrame implements Runnable {

    public interface Observer {
        void onInitiateConnection(String username);
        void onChangeUsername(String newUsername);
    }

    private final List<Observer> observers = new ArrayList<>();

    public void addObserver(Observer obs) {
        observers.add(obs);
    }

    private final JTextField textFieldUsername = new JTextField();
    private JButton buttonModify;
    private final JTextField textFieldResearch;

    private JPanel westPanel;
    private JPanel westPanel1;
    private JPanel westPanel2;
    private JPanel buttonPanel;

    private final ImageIcon[] networkIcons;
    private boolean iconsLoaded = true;

    private String currentUsername;

    public MainView(String title, String currentUsername) {

        setTitle(title);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(600, 500);
        setLocationRelativeTo(null);
        setResizable(false);

        this.currentUsername = currentUsername;

        // Load icons from resources (src/main/resources)
        this.networkIcons = new ImageIcon[3];
        try {
            for (int i = 0; i < 3; i++) {
                String path = "/network-icon" + (i + 1) + ".png";
                URL url = getClass().getResource(path);
                if (url == null) throw new IOException("Resource not found: " + path);

                Image img = ImageIO.read(url);
                this.networkIcons[i] = new ImageIcon(img.getScaledInstance(20, 20, Image.SCALE_SMOOTH));
            }
        } catch (IOException e) {
            System.err.println("Error loading images: " + e.getMessage());
            this.iconsLoaded = false;
        }

        // West 1: research
        textFieldResearch = new JTextField("Manual research");
        textFieldResearch.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        textFieldResearch.setAlignmentX(Component.CENTER_ALIGNMENT);
        textFieldResearch.setForeground(Color.GRAY);
        textFieldResearch.addFocusListener(new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
                if (textFieldResearch.getText().equals("Manual research")) {
                    textFieldResearch.setText("");
                    textFieldResearch.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (textFieldResearch.getText().isEmpty()) {
                    textFieldResearch.setText("Manual research");
                    textFieldResearch.setForeground(Color.GRAY);
                }
            }
        });

        JButton buttonSearch = new JButton("Research");
        buttonSearch.setFont(new Font("Arial", Font.PLAIN, 16));
        buttonSearch.setAlignmentX(Component.CENTER_ALIGNMENT);
        buttonSearch.addActionListener(e -> {
            String target = textFieldResearch.getText().trim();
            if (!target.isEmpty() && !target.equals("Manual research")) {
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
        labelOnlineUsers.setAlignmentX(Component.CENTER_ALIGNMENT);

        this.westPanel1 = new JPanel();
        this.westPanel1.setLayout(new BoxLayout(this.westPanel1, BoxLayout.Y_AXIS));
        this.westPanel1.add(textFieldResearch);
        this.westPanel1.add(Box.createRigidArea(new Dimension(0, 10)));
        this.westPanel1.add(buttonSearch);
        this.westPanel1.add(Box.createRigidArea(new Dimension(0, 10)));
        this.westPanel1.add(separator);
        this.westPanel1.add(Box.createRigidArea(new Dimension(0, 10)));
        this.westPanel1.add(labelOnlineUsers);
        this.westPanel1.add(Box.createRigidArea(new Dimension(0, 10)));

        // West 2: list placeholder
        this.buttonPanel = new JPanel();
        this.buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        JLabel labelPleaseWait = new JLabel("Please wait...");
        labelPleaseWait.setAlignmentX(Component.CENTER_ALIGNMENT);
        this.buttonPanel.add(Box.createVerticalGlue());
        this.buttonPanel.add(labelPleaseWait);
        this.buttonPanel.add(Box.createVerticalGlue());

        JScrollPane scrollPanel = new JScrollPane(this.buttonPanel);
        scrollPanel.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);

        this.westPanel2 = new JPanel();
        this.westPanel2.setLayout(new BoxLayout(this.westPanel2, BoxLayout.Y_AXIS));
        this.westPanel2.add(scrollPanel);

        // West build
        this.westPanel = new JPanel();
        this.westPanel.setLayout(new BoxLayout(this.westPanel, BoxLayout.Y_AXIS));
        this.westPanel.setPreferredSize(new Dimension(250, this.getHeight()));
        this.westPanel.setMaximumSize(new Dimension(250, this.getHeight()));
        this.westPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        this.westPanel.add(this.westPanel1);
        this.westPanel.add(this.westPanel2);

        // Names for tests
        this.textFieldResearch.setName("textFieldResearch");
        buttonSearch.setName("buttonSearch");
    }

    private JPanel initUserInfoPanel() {

        JLabel labelUsername = new JLabel("Username:");

        textFieldUsername.setMaximumSize(new Dimension(200, 40));
        textFieldUsername.setEditable(false);
        textFieldUsername.setName("textFieldUsername");

        buttonModify = new JButton("Change username");
        buttonModify.setName("buttonModify");
        buttonModify.addActionListener(e -> {
            String oldPseudo = this.currentUsername;

            if (buttonModify.getText().equals("Change username")) {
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
     * Refresh users list from a simple List<String>.
     * busyUsers can be null if you don't manage busy state.
     */

    public void refreshUserList(List<String> usernames, String currentUsername, List<String> busyUsers) {

        SwingUtilities.invokeLater(() -> {

            westPanel2.removeAll();

            buttonPanel = new JPanel();
            buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));

            int connectedUsersNumber = 0;

            for (String pseudo : usernames) {

                if (pseudo == null) continue;
                if (pseudo.equals(currentUsername)) continue;

                JButton buttonUser;
                if (iconsLoaded) {
                    int r = new Random().nextInt(10);
                    if (r <= 6) buttonUser = new JButton(pseudo, networkIcons[0]);
                    else if (r <= 8) buttonUser = new JButton(pseudo, networkIcons[1]);
                    else buttonUser = new JButton(pseudo, networkIcons[2]);
                } else {
                    buttonUser = new JButton(pseudo);
                }

                buttonUser.setName("buttonUserConnected" + connectedUsersNumber);
                buttonUser.setHorizontalAlignment(SwingConstants.LEFT);
                buttonUser.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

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

            JScrollPane scrollPanel = new JScrollPane(buttonPanel);
            scrollPanel.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);

            westPanel2.add(scrollPanel);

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


