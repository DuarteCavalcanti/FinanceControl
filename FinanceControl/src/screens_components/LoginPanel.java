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

public class LoginPanel extends JPanel {

    public LoginPanel() {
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

        JTextField emailField = new JTextField();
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

        JPasswordField passwordField = new JPasswordField();
        passwordField.setFont(new Font("SansSerif", Font.PLAIN, 15));
        passwordField.setOpaque(false);
        passwordField.setForeground(new Color(238, 241, 239));
        passwordField.setCaretColor(new Color(183, 255, 38));
        passwordField.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(60, 65, 64)));
        passwordField.setBounds(31, 196, 352, 35);
        passwordLabel.setLabelFor(passwordField);
        card.add(passwordField);

        JButton forgotPasswordButton = new JButton("Forgot your password?");
        forgotPasswordButton.setFont(new Font("SansSerif", Font.PLAIN, 15));
        forgotPasswordButton.setForeground(new Color(183, 255, 38));
        forgotPasswordButton.setContentAreaFilled(false);
        forgotPasswordButton.setBorder(BorderFactory.createEmptyBorder());
        forgotPasswordButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        forgotPasswordButton.setBounds(119, 256, 176, 36);
        card.add(forgotPasswordButton);

        AuthRoundedButton signInButton = new AuthRoundedButton();
        signInButton.setText("Sign In");
        signInButton.setBackground(new Color(183, 255, 38));
        signInButton.setForeground(new Color(18, 22, 17));
        signInButton.setBounds(31, 318, 352, 40);
        card.add(signInButton);

        AuthRoundedButton signUpButton = new AuthRoundedButton();
        signUpButton.setText("Sign Up");
        signUpButton.setBounds(31, 366, 352, 40);
        card.add(signUpButton);
    }
}
