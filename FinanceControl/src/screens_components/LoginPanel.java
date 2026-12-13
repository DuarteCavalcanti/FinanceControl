package screens_components;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;


import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import service.EmailValidation;
import service.LoginService;

public class LoginPanel extends JPanel implements ActionListener {
    private final LoginService loginService = new LoginService();
    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton forgotPasswordButton;
    private AuthRoundedButton signInButton;
    private AuthRoundedButton signUpButton;


    public LoginPanel() {
        this("");
    }

    public LoginPanel(String email) {
        setOpaque(false);
        setLayout(new BorderLayout());

        AuthRoundedPanel card = new AuthRoundedPanel();
        card.setPreferredSize(new Dimension(414, 494));
        card.setLayout(null);

        add(card, BorderLayout.CENTER);

        JLabel titleLabel = new JLabel("Sign In");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        titleLabel.setForeground(new Color(238, 241, 239));
        titleLabel.setBounds(31, 32, 352, 35);
        card.add(titleLabel);

        JLabel emailLabel = new JLabel("Email");
        emailLabel.setFont(new Font("SansSerif", Font.PLAIN, 15));
        emailLabel.setForeground(new Color(174, 179, 177));
        emailLabel.setBounds(31, 84, 352, 22);
        card.add(emailLabel);

        emailField = new JTextField();
        emailField.setFont(new Font("SansSerif", Font.PLAIN, 15));
        emailField.setOpaque(false);
        emailField.setForeground(new Color(238, 241, 239));
        emailField.setCaretColor(new Color(183, 255, 38));
        emailField.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(60, 65, 64)));
        emailField.setBounds(31, 111, 352, 35);
        emailLabel.setLabelFor(emailField);
        card.add(emailField);

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(new Font("SansSerif", Font.PLAIN, 15));
        passwordLabel.setForeground(new Color(174, 179, 177));
        passwordLabel.setBounds(31, 169, 352, 22);
        card.add(passwordLabel);

        passwordField = new JPasswordField();
        passwordField.setFont(new Font("SansSerif", Font.PLAIN, 15));
        passwordField.setOpaque(false);
        passwordField.setForeground(new Color(238, 241, 239));
        passwordField.setCaretColor(new Color(183, 255, 38));
        passwordField.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(60, 65, 64)));
        passwordField.setBounds(31, 196, 352, 35);
        passwordLabel.setLabelFor(passwordField);
        card.add(passwordField);

        forgotPasswordButton = new JButton("Forgot your password?");
        forgotPasswordButton.setFont(new Font("SansSerif", Font.PLAIN, 15));
        forgotPasswordButton.setForeground(new Color(183, 255, 38));
        forgotPasswordButton.setContentAreaFilled(false);
        forgotPasswordButton.setBorder(BorderFactory.createEmptyBorder());
        forgotPasswordButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        forgotPasswordButton.setBounds(119, 256, 176, 36);
        card.add(forgotPasswordButton);

        signInButton = new AuthRoundedButton();
        signInButton.setText("Sign In");
        signInButton.setBackground(new Color(183, 255, 38));
        signInButton.setForeground(new Color(18, 22, 17));
        signInButton.setBounds(31, 318, 352, 40);
        card.add(signInButton);

        signUpButton = new AuthRoundedButton();
        signUpButton.setText("Sign Up");
        signUpButton.setBounds(31, 366, 352, 40);
        card.add(signUpButton);

        emailField.setText(EmailValidation.normalize(email));
        emailField.addActionListener(this);
        passwordField.addActionListener(this);
        forgotPasswordButton.addActionListener(this);
        signInButton.addActionListener(this);
        signUpButton.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        if (event.getSource() == forgotPasswordButton) {
            passwordField.setText("");
            showPage(new main_screens.ResetPasswordPage(emailField.getText()));
        } else if (event.getSource() == signUpButton) {
            passwordField.setText("");
            showPage(new main_screens.SignUpEmailPage(emailField.getText()));
        } else if (event.getSource() == emailField) {
            passwordField.requestFocusInWindow();
        } else {
            signIn();
        }
    }

    private void signIn() {
        String password = new String(passwordField.getPassword());
        String message = loginService.login(emailField.getText(), password);
        passwordField.setText("");
        if (message.length() > 0) {
            JOptionPane.showMessageDialog(this, message);
            return;
        }

        main_screens.StartPage page = new main_screens.StartPage(loginService);
        showPage(page);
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
