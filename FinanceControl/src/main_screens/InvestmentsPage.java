package main_screens;

import java.awt.BorderLayout;

import javax.swing.JPanel;

import screens_components.InvestmentsPanel;

public class InvestmentsPage extends JPanel {
    private static final long serialVersionUID = 1L;

    private final InvestmentsPanel investmentsPanel = new InvestmentsPanel();

    public InvestmentsPanel getInvestmentsPanel() {
        return investmentsPanel;
    }

    public InvestmentsPage() {
        setOpaque(false);
        setLayout(new BorderLayout());

        add(investmentsPanel, BorderLayout.CENTER);
    }
}
