 feature/cost-of-living
package main_screens;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;

import model.User;
import screens_components.MonthSelectorPanel;
import screens_components.OverviewPanel;
import screens_components.SidePanel;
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
        CostOfLivingPage costOfLivingPage = new CostOfLivingPage();
        OverviewPanel overviewPanel = new OverviewPanel(
            userId, investmentsPage.getInvestmentsPanel(), costOfLivingPage.getCostOfLivingPanel()
        );

        CardLayout sectionsLayout = new CardLayout();
        JPanel sections = new JPanel(sectionsLayout);
        sections.setOpaque(false);
        sections.add(overviewPanel, "overview");
        sections.add(investmentsPage, "investments");
        sections.add(costOfLivingPage, "cost_of_living");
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

        ActionListener openCostOfLiving = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                sidePanel.selectCostOfLiving();
                sectionsLayout.show(sections, "cost_of_living");
            }
        };
        sidePanel.addCostOfLivingListener(openCostOfLiving);
        overviewPanel.addExpensesListener(openCostOfLiving);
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

package main_screens;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;

import model.User;
import screens_components.MonthSelectorPanel;
import screens_components.OverviewPanel;
import screens_components.PerformancePanel;
import screens_components.SidePanel;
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
    }it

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

        OverviewPanel overviewPanel = new OverviewPanel(
                userId,
                investmentsPage.getInvestmentsPanel()
        );

        CardLayout sectionsLayout = new CardLayout();
        JPanel sections = new JPanel(sectionsLayout);
        sections.setOpaque(false);

        sections.add(overviewPanel, "overview");
        sections.add(investmentsPage, "investments");

        PerformancePanel performancePanel = new PerformancePanel(userId);
        sections.add(performancePanel, "performance");

        monthSelectorPanel.setMonthChangeListener(
        performancePanel::setSelectedMonth
        );

        content.add(sections, BorderLayout.CENTER);
        monthSelectorPanel.setOverviewPanel(overviewPanel);

        ActionListener openOverview = event -> {
            sidePanel.selectOverview();
            sectionsLayout.show(sections, "overview");
        };

        ActionListener openInvestments = event -> {
            sidePanel.selectInvestments();
            sectionsLayout.show(sections, "investments");
        };

        ActionListener openPerformance = event -> {
        sidePanel.selectPerformance();
        sectionsLayout.show(sections, "performance");
        };

        sidePanel.addOverviewListener(openOverview);
        sidePanel.addInvestmentsListener(openInvestments);
        sidePanel.addPerformanceListener(openPerformance);

        overviewPanel.addInvestmentsListener(openInvestments);

        sectionsLayout.show(sections, "overview");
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
main
}