package screens_components;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;

import javax.imageio.ImageIO;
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

    // Dimensions
    private static final int PANEL_WIDTH = 228;
    private static final int PANEL_PREFERRED_HEIGHT = 480;
    private static final int BUTTON_WIDTH = 200;
    private static final int BUTTON_HEIGHT = 46;
    private static final int BUTTON_LEFT_PADDING = 20;
    private static final double BUTTON_CORNER_RADIUS = 9.2;
    private static final int ICON_SIZE = 24;
    private static final int ICON_TEXT_GAP = 20;
    private static final int SECTION_TITLE_GAP = 15;
    private static final int SECTION_GAP = 34;
    private static final int BUTTON_GAP = 3;

    // Colors
    private static final Color TEXT_COLOR = new Color(0xF5F7F8);
    private static final Color SECTION_COLOR = new Color(0xAEB5BA);
    private static final Color SELECTED_TEXT_COLOR = new Color(0xBEF34C);
    private static final Color SELECTED_BACKGROUND = new Color(0x293315);
    private static final Color DIVIDER_COLOR = new Color(0x555B5D);

    private static final Font BUTTON_FONT = new Font("Inter", Font.BOLD, 17);
    private static final Font SECTION_FONT = new Font("Inter", Font.BOLD, 14);

    public SidePanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_PREFERRED_HEIGHT));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 0, 1, DIVIDER_COLOR),
            BorderFactory.createEmptyBorder(35, 14, 0, 13)
        ));

        JToggleButton overviewButton = new SideButton("Overview");
        JToggleButton performanceButton = new SideButton("Performance");
        JToggleButton investmentsButton = new SideButton("Investments");
        JToggleButton costOfLivingButton = new SideButton("Cost Of Living");

        configureIcons(overviewButton, "OverviewIcon");
        configureIcons(performanceButton, "PerformanceIcon");
        configureIcons(investmentsButton, "InvestmentsIcon");
        configureIcons(costOfLivingButton, "CostOfLivingIcon");

        // Just one selection
        ButtonGroup navigation = new ButtonGroup();

        navigation.add(overviewButton);
        navigation.add(performanceButton);
        navigation.add(investmentsButton);
        navigation.add(costOfLivingButton);

        // MAIN
        add(createSectionTitle("MAIN"));
        add(Box.createVerticalStrut(SECTION_TITLE_GAP));
        add(overviewButton);
        add(Box.createVerticalStrut(SECTION_GAP));

        // ANALYSIS
        add(createSectionTitle("ANALYSIS"));
        add(Box.createVerticalStrut(SECTION_TITLE_GAP));
        add(performanceButton);
        add(Box.createVerticalStrut(BUTTON_GAP));
        add(investmentsButton);
        add(Box.createVerticalStrut(BUTTON_GAP));
        add(costOfLivingButton);

        overviewButton.setSelected(true);
    }

    private JLabel createSectionTitle(String text) {
        JLabel title = new JLabel(text);

        title.setFont(SECTION_FONT);
        title.setForeground(SECTION_COLOR);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        return title;
    }

    // Switch to selected
    private void configureIcons(JToggleButton button, String name) {
        button.setIcon(loadIcon("/icons_sidebar/" + name + ".png"));
        button.setSelectedIcon(loadIcon("/icons_sidebar/" + name + "_Selected.png"));
    }

    private ImageIcon loadIcon(String path) {
        URL resource = getClass().getResource(path);

        if (resource == null) {
            throw new IllegalStateException("Icon not found: " + path);
        }

        BufferedImage original;
        try {
            original = ImageIO.read(resource);
        } catch (IOException e) {
            throw new IllegalStateException("Could not load icon: " + path, e);
        }

        if (original == null) {
            throw new IllegalStateException("Invalid icon format: " + path);
        }

        double scale = Math.min(
            (double) ICON_SIZE / original.getWidth(),
            (double) ICON_SIZE / original.getHeight()
        );

        int width = Math.max(1, (int) Math.round(original.getWidth() * scale));
        int height = Math.max(1, (int) Math.round(original.getHeight() * scale));
        int x = (ICON_SIZE - width) / 2;
        int y = (ICON_SIZE - height) / 2;

        BufferedImage image = new BufferedImage(
            ICON_SIZE, ICON_SIZE, BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g2 = image.createGraphics();
        g2.setRenderingHint(
            RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_BICUBIC
        );
        g2.drawImage(original, x, y, width, height, null);
        g2.dispose();

        return new ImageIcon(image);
    }

    // Characteristics for the buttons
    private static class SideButton extends JToggleButton {

        private static final long serialVersionUID = 1L;

        private SideButton(String text) {
            super(text);

            setFont(BUTTON_FONT);
            setForeground(TEXT_COLOR);
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setHorizontalAlignment(SwingConstants.LEFT);
            setHorizontalTextPosition(SwingConstants.RIGHT);
            setBorder(BorderFactory.createEmptyBorder(0, BUTTON_LEFT_PADDING, 0, 0));
            setIconTextGap(ICON_TEXT_GAP);

            setContentAreaFilled(false);
            setOpaque(false);
            setBorderPainted(false);
            setFocusPainted(false);

            Dimension size = new Dimension(BUTTON_WIDTH, BUTTON_HEIGHT);

            setPreferredSize(size);
            setMinimumSize(size);
            setMaximumSize(size);

            addItemListener(event ->
                setForeground(isSelected() ? SELECTED_TEXT_COLOR : TEXT_COLOR)
            );
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (isSelected()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );
                g2.setColor(SELECTED_BACKGROUND);
                double arc = BUTTON_CORNER_RADIUS * 2;
                g2.fill(new RoundRectangle2D.Double(
                    0, 0, getWidth(), getHeight(), arc, arc
                ));
                g2.dispose();
            }

            // Overlay the background
            super.paintComponent(g);
        }
    }
}