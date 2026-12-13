package main_screens;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import screens_components.MonthSelectorPanel;
import screens_components.OverviewPanel;
import screens_components.SidePanel;
import model.User;
import service.LoginService;

public class StartPage extends JFrame {

    private static final long serialVersionUID = 1L;

    private JPanel content;
    private LoginService loginService;

    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    StartPage frame = new StartPage();
                    frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public StartPage() {
        initialize(0);
    }

    public StartPage(LoginService loginService) {
        if (loginService == null || !loginService.isLoggedIn()) {
            throw new IllegalArgumentException("Login is required.");
        }

        this.loginService = loginService;
        initialize(loginService.getCurrentUser().getId());
    }

    private void initialize(int userId) {
        setTitle("FinanceControl");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 1100, 650);

        content = new JPanel();
        content.setBackground(new Color(17, 20, 24));
        content.setBorder(new EmptyBorder(5, 5, 5, 5));
        content.setLayout(new BorderLayout(0, 0));
        setContentPane(content);

        MonthSelectorPanel monthSelectorPanel = new MonthSelectorPanel();
        content.add(monthSelectorPanel, BorderLayout.NORTH);
        content.add(new SidePanel(), BorderLayout.WEST);

        OverviewPanel overviewPanel = new OverviewPanel(userId);
        content.add(overviewPanel, BorderLayout.CENTER);
        monthSelectorPanel.setOverviewPanel(overviewPanel);
    }

    public User getCurrentUser() {
        if (loginService == null) {
            return null;
        }

        return loginService.getCurrentUser();
    }

    public void logout() {
        if (loginService != null) {
            loginService.logout();
        }

        dispose();
    }
}
