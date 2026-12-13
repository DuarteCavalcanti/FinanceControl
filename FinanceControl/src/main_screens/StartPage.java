package main_screens;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.EventQueue;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;

import screens_components.MonthSelectorPanel;
import screens_components.OverviewPanel;
import screens_components.SidePanel;

public class StartPage extends JFrame {
    private static final long serialVersionUID = 1L;

    public static void main(String[] args) {
        EventQueue.invokeLater(new StartPageLauncher());
    }

    public StartPage() {
        setTitle("FinanceControl");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 1100, 650);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(new Color(0x111418));
        content.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        setContentPane(content);

        content.add(new MonthSelectorPanel(), BorderLayout.NORTH);
        content.add(new SidePanel(), BorderLayout.WEST);
        content.add(new OverviewPanel(), BorderLayout.CENTER);
    }
}

class StartPageLauncher implements Runnable {
    @Override
    public void run() {
        StartPage page = new StartPage();
        page.setVisible(true);
    }
}
