package screens_components;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class MenuPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    public MenuPanel() {
        Color menuBackground = new Color(17, 21, 23);
        Color buttonText = new Color(175, 183, 188);
        Font sectionFont = new Font("Segoe UI", Font.PLAIN, 10);
        Font buttonFont = new Font("Segoe UI", Font.PLAIN, 12);

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(menuBackground);
        setPreferredSize(new Dimension(150, 0));
        setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(40, 44, 46)));

        JLabel mainLabel = new JLabel("MAIN");
        mainLabel.setFont(sectionFont);
        add(mainLabel);

        JButton overviewButton = new JButton("Overview");
        overviewButton.setFont(buttonFont);
        overviewButton.setForeground(new Color(190, 220, 85));
        overviewButton.setBackground(new Color(42, 54, 20));
        add(overviewButton);

        JLabel analysisLabel = new JLabel("ANALYSIS");
        analysisLabel.setFont(sectionFont);
        add(analysisLabel);

        JButton performanceButton = new JButton("Performance");
        performanceButton.setFont(buttonFont);
        performanceButton.setForeground(buttonText);
        performanceButton.setBackground(menuBackground);
        add(performanceButton);

        JButton investmentsButton = new JButton("Investments");
        investmentsButton.setForeground(buttonText);
        investmentsButton.setBackground(menuBackground);
        add(investmentsButton);

        JButton costOfLivingButton = new JButton("Cost of living");
        costOfLivingButton.setForeground(buttonText);
        costOfLivingButton.setFont(buttonFont);
        costOfLivingButton.setBackground(menuBackground);
        add(costOfLivingButton);
    }
}
