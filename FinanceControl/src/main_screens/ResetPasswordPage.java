package main_screens;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;

import javax.swing.JFrame;
import javax.swing.JPanel;

import screens_components.ResetPasswordPanel;

public class ResetPasswordPage extends JFrame {

    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                ResetPasswordPage window = new ResetPasswordPage();
                window.setLocationRelativeTo(null);
                window.setVisible(true);
            }
        });
    }

    public ResetPasswordPage() {
        this("");
    }

    public ResetPasswordPage(String email) {
        setTitle("FinanceControl - Reset Password");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1100, 650);
        setMinimumSize(new Dimension(460, 555));

        JPanel backgroundPanel = new JPanel();
        backgroundPanel.setBackground(new Color(19, 23, 25));
        backgroundPanel.setLayout(new GridBagLayout());
        setContentPane(backgroundPanel);

        ResetPasswordPanel form = new ResetPasswordPanel(email);
        GridBagConstraints formConstraints = new GridBagConstraints();
        formConstraints.gridx = 0;
        formConstraints.gridy = 0;
        backgroundPanel.add(form, formConstraints);
    }
}
