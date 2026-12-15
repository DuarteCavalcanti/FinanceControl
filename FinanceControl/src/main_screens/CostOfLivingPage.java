package main_screens;

import java.awt.BorderLayout;

import javax.swing.JPanel;

import screens_components.CostOfLivingPanel;

public class CostOfLivingPage extends JPanel {

    private static final long serialVersionUID = 1L;
    private final CostOfLivingPanel costOfLivingPanel = new CostOfLivingPanel();

    public CostOfLivingPage() {
        setOpaque(false);
        setLayout(new BorderLayout());
        add(costOfLivingPanel, BorderLayout.CENTER);
    }

    public CostOfLivingPanel getCostOfLivingPanel() {
        return costOfLivingPanel;
    }
}