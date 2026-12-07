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

public class StartPage extends JFrame {

    private static final long serialVersionUID = 1L;

    private JPanel content;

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
        setTitle("FinanceControl");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 1100, 650);

        content = new JPanel();
        content.setBackground(new Color(17, 20, 24));
        content.setBorder(new EmptyBorder(5, 5, 5, 5));
        content.setLayout(new BorderLayout(0, 0));
        setContentPane(content);

        content.add(new MonthSelectorPanel(), BorderLayout.NORTH);
        content.add(new SidePanel(), BorderLayout.WEST);

        OverviewPanel overviewPanel = new OverviewPanel();
        content.add(overviewPanel, BorderLayout.CENTER);
    }
}