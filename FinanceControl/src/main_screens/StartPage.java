package main_screens;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;

import screens_components.MonthSelectorPanel;
import screens_components.OverviewPanel;
import screens_components.SidePanel;
import model.User;
import service.LoginService;

public class StartPage extends JFrame {
    private static final long serialVersionUID = 1L;

    private LoginService loginService;

    public static void main(String[] args) {
        LoginPage.main(args);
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

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(new Color(0x131719));
        content.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        setContentPane(content);

        MonthSelectorPanel monthSelectorPanel = new MonthSelectorPanel();
        content.add(monthSelectorPanel, BorderLayout.NORTH);
        SidePanel sidePanel = new SidePanel();
        content.add(sidePanel, BorderLayout.WEST);

        InvestmentsPage investmentsPage = new InvestmentsPage();
        OverviewPanel overviewPanel = new OverviewPanel(userId, investmentsPage.getInvestmentsPanel());
        // O CardLayout alterna as telas sem perder o mês e os filtros selecionados.
        CardLayout sectionsLayout = new CardLayout();
        JPanel sections = new JPanel(sectionsLayout);
        sections.setOpaque(false);
        sections.add(overviewPanel, "overview");
        sections.add(investmentsPage, "investments");
        content.add(sections, BorderLayout.CENTER);
        monthSelectorPanel.setOverviewPanel(overviewPanel);

        sidePanel.addOverviewListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                sectionsLayout.show(sections, "overview");
            }
        });

        ActionListener openInvestments = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                sidePanel.selectInvestments();
                sectionsLayout.show(sections, "investments");
            }
        };
        sidePanel.addInvestmentsListener(openInvestments);
        overviewPanel.addInvestmentsListener(openInvestments);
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
