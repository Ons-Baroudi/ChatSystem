/*
package chatsytem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * First window: asks for username.
 */
/*
public class ViewGetLogin extends JFrame {

    public interface Observer {
        void onLoginSubmitted(String username);
    }

    private final List<Observer> observers = new ArrayList<>();

    public void addObserver(Observer obs) {
        observers.add(obs);
    }

    private final JTextField textFieldUsername = new JTextField(15);
    private final JButton buttonSend = new JButton("Send");

    public ViewGetLogin(String title) {

        super(title);
        setSize(500, 110);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Names (si tu fais des tests)
        buttonSend.setName("buttonSend");
        textFieldUsername.setName("textFieldUsername");

        buildUI();
        setVisible(true);
    }

    private void buildUI() {

        // North
        JLabel labelWelcome = new JLabel("Welcome", SwingConstants.CENTER);
        labelWelcome.setFont(new Font("Arial", Font.BOLD, 12));

        // Center
        JLabel labelPseudo = new JLabel("Enter your username: ");

        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        centerPanel.add(labelPseudo);
        centerPanel.add(textFieldUsername);
        centerPanel.add(buttonSend);

        // South
        JLabel labelDateTime = new JLabel(getCurrentDate(), SwingConstants.CENTER);

        // Layout
        setLayout(new BorderLayout());
        add(labelWelcome, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(labelDateTime, BorderLayout.SOUTH);

        // Actions
        buttonSend.addActionListener(e -> notifyLogin());

        textFieldUsername.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    notifyLogin();
                }
            }
        });
    }

    private void notifyLogin() {
        String pseudo = textFieldUsername.getText().trim();
        for (Observer obs : observers) {
            obs.onLoginSubmitted(pseudo);
        }
        textFieldUsername.setText("");
    }

    public void displayErrorPopup(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private String getCurrentDate() {
        SimpleDateFormat formatter = new SimpleDateFormat("dd MMMMM yyyy", Locale.US);
        return formatter.format(new Date());
    }
}
*/
