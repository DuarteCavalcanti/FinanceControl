package screens_components;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;


import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import service.EmailValidation;
import service.LoginService;

public class SignUpPasswordPanel extends JPanel implements ActionListener {
    private final LoginService loginService = new LoginService();
    private final String email;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private AuthRoundedButton nextButton;
    private AuthRoundedButton backButton;


    public SignUpPasswordPanel() {
        this("");
    }

    public SignUpPasswordPanel(String email) {
        this.email = EmailValidation.normalize(email);
        setOpaque(false);
        setLayout(new BorderLayout());

        AuthRoundedPanel card = new AuthRoundedPanel();
        card.setPreferredSize(new Dimension(414, 382));
        card.setLayout(null);

        add(card, BorderLayout.CENTER);

        JLabel titleLabel = new JLabel("Put your password");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        titleLabel.setForeground(new Color(238, 241, 239));
        titleLabel.setBounds(31, 32, 352, 35);
        card.add(titleLabel);

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(new Font("SansSerif", Font.PLAIN, 15));
        passwordLabel.setForeground(new Color(174, 179, 177));
        passwordLabel.setBounds(31, 84, 352, 22);
        card.add(passwordLabel);

        passwordField = new JPasswordField();
        passwordField.setFont(new Font("SansSerif", Font.PLAIN, 15));
        passwordField.setOpaque(false);
        passwordField.setForeground(new Color(238, 241, 239));
        passwordField.setCaretColor(new Color(183, 255, 38));
        passwordField.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(60, 65, 64)));
        passwordField.setBounds(31, 111, 352, 35);
        passwordLabel.setLabelFor(passwordField);
        card.add(passwordField);

        JLabel confirmPasswordLabel = new JLabel("Password Again");
        confirmPasswordLabel.setFont(new Font("SansSerif", Font.PLAIN, 15));
        confirmPasswordLabel.setForeground(new Color(174, 179, 177));
        confirmPasswordLabel.setBounds(31, 170, 352, 22);
        card.add(confirmPasswordLabel);

        confirmPasswordField = new JPasswordField();
        confirmPasswordField.setFont(new Font("SansSerif", Font.PLAIN, 15));
        confirmPasswordField.setOpaque(false);
        confirmPasswordField.setForeground(new Color(238, 241, 239));
        confirmPasswordField.setCaretColor(new Color(183, 255, 38));
        confirmPasswordField.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(60, 65, 64)));
        confirmPasswordField.setBounds(31, 197, 352, 35);
        confirmPasswordLabel.setLabelFor(confirmPasswordField);
        card.add(confirmPasswordField);

        nextButton = new AuthRoundedButton();
        nextButton.setText("Next");
        nextButton.setBackground(new Color(183, 255, 38));
        nextButton.setForeground(new Color(18, 22, 17));
        nextButton.setBounds(31, 259, 352, 40);
        card.add(nextButton);

        backButton = new AuthRoundedButton();
        backButton.setText("Back");
        backButton.setBounds(31, 307, 352, 40);
        card.add(backButton);
        passwordField.addActionListener(this);
        confirmPasswordField.addActionListener(this);
        nextButton.addActionListener(this);
        backButton.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        if (event.getSource() == backButton) {
            passwordField.setText("");
            confirmPasswordField.setText("");
            showPage(new main_screens.SignUpEmailPage(email));
            return;
        }
        if (!EmailValidation.isValid(email)) {
            JOptionPane.showMessageDialog(this, "Enter your email first.");
            showPage(new main_screens.SignUpEmailPage());
            return;
        }
        String password = new String(passwordField.getPassword());
        String confirmation = new String(confirmPasswordField.getPassword());
        String message = loginService.register(email, password, confirmation);
        if (message.length() > 0) {
            JOptionPane.showMessageDialog(this, message);
            return;
        }
        passwordField.setText("");
        confirmPasswordField.setText("");
        JOptionPane.showMessageDialog(this, "Account created successfully. Sign in to continue.");
        showPage(new main_screens.LoginPage(email));
    }

    private void showPage(JFrame page) {
        Window previous = SwingUtilities.getWindowAncestor(this);
        page.setLocationRelativeTo(previous);
        page.setVisible(true);
        if (previous != null) {
            previous.dispose();
        }
    }

}
