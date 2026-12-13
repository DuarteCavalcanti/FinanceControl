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

public class SignUpEmailPanel extends JPanel implements ActionListener {
    private final LoginService loginService = new LoginService();
    private JTextField emailField;
    private AuthRoundedButton nextButton;
    private AuthRoundedButton backButton;


    public SignUpEmailPanel() {
        this("");
    }

    public SignUpEmailPanel(String email) {
        setOpaque(false);
        setLayout(new BorderLayout());

        AuthRoundedPanel card = new AuthRoundedPanel();
        card.setPreferredSize(new Dimension(414, 308));
        card.setLayout(null);

        add(card, BorderLayout.CENTER);

        JLabel titleLabel = new JLabel("What your email?");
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

        nextButton = new AuthRoundedButton();
        nextButton.setText("Next");
        nextButton.setBackground(new Color(183, 255, 38));
        nextButton.setForeground(new Color(18, 22, 17));
        nextButton.setBounds(31, 185, 352, 40);
        card.add(nextButton);

        backButton = new AuthRoundedButton();
        backButton.setText("Back");
        backButton.setBounds(31, 233, 352, 40);
        card.add(backButton);
        emailField.setText(EmailValidation.normalize(email));
        emailField.addActionListener(this);
        nextButton.addActionListener(this);
        backButton.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        if (event.getSource() == backButton) {
            showPage(new main_screens.LoginPage(emailField.getText()));
            return;
        }
        String message = loginService.validateRegistrationEmail(emailField.getText());
        if (message.length() > 0) {
            JOptionPane.showMessageDialog(this, message);
            return;
        }
        showPage(new main_screens.SignUpPasswordPage(EmailValidation.normalize(emailField.getText())));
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
