 feature/cost-of-living
package screens_components;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;

public class SidePanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final int ICON_SIZE = 24;
    private static final int TITLE_GAP = 15;
    private static final Color SELECTED_BACKGROUND = new Color(0x293315);
    private static final Font TITLE_FONT = new Font("Inter", Font.BOLD, 14);
    private static final Font BUTTON_FONT = new Font("Inter Medium", Font.PLAIN, 17);

    private final JToggleButton overviewButton;
    private final JToggleButton investmentsButton;
    private final JToggleButton costOfLivingButton;

    public SidePanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(228, 480));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 0, 1, UiStyle.DIVIDER),
            BorderFactory.createEmptyBorder(35, 14, 0, 13)
        ));

        ButtonGroup navigation = new ButtonGroup();
        addSectionTitle("MAIN");
        overviewButton = addNavigationButton(navigation, "Overview", "OverviewIcon");
        overviewButton.setSelected(true);

        add(Box.createVerticalStrut(34));
        addSectionTitle("ANALYSIS");

        addNavigationButton(navigation, "Performance", "PerformanceIcon");
        add(Box.createVerticalStrut(3));
        investmentsButton = addNavigationButton(navigation, "Investments", "InvestmentsIcon");
        add(Box.createVerticalStrut(3));
        costOfLivingButton = addNavigationButton(navigation, "Cost Of Living", "CostOfLivingIcon");
    }

    public void addOverviewListener(ActionListener listener) {
        overviewButton.addActionListener(listener);
    }

    public void addInvestmentsListener(ActionListener listener) {
        investmentsButton.addActionListener(listener);
    }

    public void addCostOfLivingListener(ActionListener listener) {
        costOfLivingButton.addActionListener(listener);
    }

    public void selectInvestments() {
        investmentsButton.setSelected(true);
    }

    public void selectCostOfLiving() {
        costOfLivingButton.setSelected(true);
    }

    private void addSectionTitle(String text) {
        JLabel title = UiStyle.label(text, TITLE_FONT, UiStyle.MUTED);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(title);
        add(Box.createVerticalStrut(TITLE_GAP));
    }

    private RoundedToggleButton addNavigationButton(ButtonGroup group, String text, String iconName) {
        RoundedToggleButton button = new RoundedToggleButton(text, SELECTED_BACKGROUND, UiStyle.GREEN);
        button.setFont(BUTTON_FONT);
        button.setIcon(loadIcon(iconName + ".png"));
        button.setSelectedIcon(loadIcon(iconName + "_Selected.png"));

        Dimension size = new Dimension(200, 46);
        button.setMinimumSize(size);
        button.setPreferredSize(size);
        button.setMaximumSize(size);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
        button.setIconTextGap(20);

        group.add(button);
        add(button);
        return button;
    }

    private ImageIcon loadIcon(String fileName) {
        ImageIcon icon = UiStyle.scaleIcon(UiStyle.icon("/icons_sidebar/" + fileName), ICON_SIZE);
        BufferedImage square = new BufferedImage(ICON_SIZE, ICON_SIZE, BufferedImage.TYPE_INT_ARGB);
        int x = (ICON_SIZE - icon.getIconWidth()) / 2;
        int y = (ICON_SIZE - icon.getIconHeight()) / 2;
        Graphics graphics = square.createGraphics();
        graphics.drawImage(icon.getImage(), x, y, null);
        graphics.dispose();
        return new ImageIcon(square);
    }
}

package screens_components;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;

public class SidePanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final int ICON_SIZE = 24;
    private static final int TITLE_GAP = 15;
    private static final Color SELECTED_BACKGROUND = new Color(0x293315);
    private static final Font TITLE_FONT = new Font("Inter", Font.BOLD, 14);
    private static final Font BUTTON_FONT = new Font("Inter Medium", Font.PLAIN, 17);

    private final JToggleButton overviewButton;
    private final JToggleButton performanceButton;
    private final JToggleButton investmentsButton;
    private final JToggleButton costOfLivingButton;

    public SidePanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(228, 480));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 0, 1, UiStyle.DIVIDER),
            BorderFactory.createEmptyBorder(35, 14, 0, 13)
        ));

        ButtonGroup navigation = new ButtonGroup();

        addSectionTitle("MAIN");

        overviewButton = addNavigationButton(
            navigation, "Overview", "OverviewIcon"
        );
        overviewButton.setSelected(true);

        add(Box.createVerticalStrut(34));
        addSectionTitle("ANALYSIS");

        performanceButton = addNavigationButton(
            navigation, "Performance", "PerformanceIcon"
        );

        add(Box.createVerticalStrut(3));

        investmentsButton = addNavigationButton(
            navigation, "Investments", "InvestmentsIcon"
        );

        add(Box.createVerticalStrut(3));

        costOfLivingButton = addNavigationButton(
            navigation, "Cost Of Living", "CostOfLivingIcon"
        );
    }

    public void addOverviewListener(ActionListener listener) {
        overviewButton.addActionListener(listener);
    }

    public void addPerformanceListener(ActionListener listener) {
        performanceButton.addActionListener(listener);
    }

    public void addInvestmentsListener(ActionListener listener) {
        investmentsButton.addActionListener(listener);
    }

    public void addCostOfLivingListener(ActionListener listener) {
        costOfLivingButton.addActionListener(listener);
    }

    public void selectOverview() {
        overviewButton.setSelected(true);
    }

    public void selectPerformance() {
        performanceButton.setSelected(true);
    }

    public void selectInvestments() {
        investmentsButton.setSelected(true);
    }

    public void selectCostOfLiving() {
        costOfLivingButton.setSelected(true);
    }

    private void addSectionTitle(String text) {
        JLabel title = UiStyle.label(text, TITLE_FONT, UiStyle.MUTED);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(title);
        add(Box.createVerticalStrut(TITLE_GAP));
    }

    private RoundedToggleButton addNavigationButton(
        ButtonGroup group, String text, String iconName
    ) {
        RoundedToggleButton button = new RoundedToggleButton(
            text, SELECTED_BACKGROUND, UiStyle.GREEN
        );

        button.setFont(BUTTON_FONT);
        button.setIcon(loadIcon(iconName + ".png"));
        button.setSelectedIcon(loadIcon(iconName + "_Selected.png"));

        Dimension size = new Dimension(200, 46);
        button.setMinimumSize(size);
        button.setPreferredSize(size);
        button.setMaximumSize(size);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
        button.setIconTextGap(20);

        group.add(button);
        add(button);

        return button;
    }

    private ImageIcon loadIcon(String fileName) {
        ImageIcon icon = UiStyle.scaleIcon(
            UiStyle.icon("/icons_sidebar/" + fileName), ICON_SIZE
        );

        BufferedImage square = new BufferedImage(
            ICON_SIZE, ICON_SIZE, BufferedImage.TYPE_INT_ARGB
        );

        int x = (ICON_SIZE - icon.getIconWidth()) / 2;
        int y = (ICON_SIZE - icon.getIconHeight()) / 2;

        Graphics graphics = square.createGraphics();
        graphics.drawImage(icon.getImage(), x, y, null);
        graphics.dispose();

        return new ImageIcon(square);
    }
}
 main
