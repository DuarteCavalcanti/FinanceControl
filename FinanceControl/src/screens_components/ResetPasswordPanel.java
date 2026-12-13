package screens_components;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;


import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import service.EmailValidation;
import service.LoginService;

import java.awt.GridLayout;
import javax.swing.JPasswordField;

public class ResetPasswordPanel extends JPanel implements ActionListener {
    private final LoginService loginService = new LoginService();
    private JTextField emailField;
    private AuthRoundedButton sendCodeButton;
    private AuthRoundedButton backButton;


    public ResetPasswordPanel() {
        this("");
    }

    public ResetPasswordPanel(String email) {
        setOpaque(false);
        setLayout(new BorderLayout());

        AuthRoundedPanel card = new AuthRoundedPanel();
        card.setPreferredSize(new Dimension(414, 308));
        card.setLayout(null);

        add(card, BorderLayout.CENTER);

        JLabel titleLabel = new JLabel("Reset Password");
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

        sendCodeButton = new AuthRoundedButton();
        sendCodeButton.setText("Send Me Code");
        sendCodeButton.setBackground(new Color(183, 255, 38));
        sendCodeButton.setForeground(new Color(18, 22, 17));
        sendCodeButton.setBounds(31, 185, 352, 40);
        card.add(sendCodeButton);

        backButton = new AuthRoundedButton();
        backButton.setText("Back");
        backButton.setBounds(31, 233, 352, 40);
        card.add(backButton);
        emailField.setText(EmailValidation.normalize(email));
        emailField.addActionListener(this);
        sendCodeButton.addActionListener(this);
        backButton.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        if (event.getSource() == backButton) {
            loginService.cancelPasswordReset();
            showPage(new main_screens.LoginPage(emailField.getText()));
            return;
        }
        requestCode();
    }

    private void requestCode() {
        String message = loginService.requestPasswordReset(emailField.getText());
        if (message.length() > 0) {
            JOptionPane.showMessageDialog(this, message);
            return;
        }
        JOptionPane.showMessageDialog(this,
            "LOCAL DEMO - No email was sent.\nCode: " + loginService.getDemoResetCode()
                + "\nValid for 5 minutes, with a maximum of 5 attempts.",
            "Password recovery demo", JOptionPane.INFORMATION_MESSAGE);

        while (loginService.hasActiveReset()) {
            String code = JOptionPane.showInputDialog(this, "Enter the code shown in the local demo:");
            if (code == null) {
                loginService.cancelPasswordReset();
                return;
            }
            message = loginService.verifyResetCode(code);
            if (message.length() == 0) {
                changePassword();
                return;
            }
            JOptionPane.showMessageDialog(this, message);
        }
    }

    private void changePassword() {
        JPasswordField password = new JPasswordField(20);
        JPasswordField confirmation = new JPasswordField(20);
        JPanel form = new JPanel(new GridLayout(4, 1, 0, 8));
        form.add(new JLabel("New password"));
        form.add(password);
        form.add(new JLabel("Confirm password"));
        form.add(confirmation);

        while (loginService.hasActiveReset()) {
            int choice = JOptionPane.showConfirmDialog(this, form, "Set a new password",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (choice != JOptionPane.OK_OPTION) {
                password.setText("");
                confirmation.setText("");
                loginService.cancelPasswordReset();
                return;
            }
            String message = loginService.resetPassword(
                new String(password.getPassword()), new String(confirmation.getPassword()));
            password.setText("");
            confirmation.setText("");
            if (message.length() == 0) {
                JOptionPane.showMessageDialog(this, "Password updated. Sign in with your new password.");
                showPage(new main_screens.LoginPage(emailField.getText()));
                return;
            }
            JOptionPane.showMessageDialog(this, message);
        }
        JOptionPane.showMessageDialog(this, "The code has expired. Request a new code.");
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
