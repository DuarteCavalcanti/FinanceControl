package main_screens;

import java.awt.BorderLayout;

import javax.swing.JPanel;

import screens_components.InvestmentsPanel;

public class InvestmentsPage extends JPanel {
    private static final long serialVersionUID = 1L;

    public InvestmentsPage() {
        setOpaque(false);
        setLayout(new BorderLayout());

        InvestmentsPanel investmentsPanel = new InvestmentsPanel();
        add(investmentsPanel, BorderLayout.CENTER);
    }
}
