package screens_components;

<<<<<<< HEAD
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.format.DateTimeFormatter;
import java.time.YearMonth;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class MonthSelectorPanel extends JPanel implements ActionListener {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter MONTH_FORMAT =
        DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);

    private YearMonth selectedMonth = YearMonth.now();
    private final JLabel monthLabel;
    private final JButton previousButton;
    private final JButton nextButton;

    public MonthSelectorPanel() {
        super(new FlowLayout(FlowLayout.CENTER, 10, 10));
        setOpaque(false);
        setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UiStyle.DIVIDER));

        previousButton = createArrow("\u25C0", "Previous month");
        nextButton = createArrow("\u25B6", "Next month");
        monthLabel = UiStyle.label(selectedMonth.format(MONTH_FORMAT),
            new Font("Inter SemiBold", Font.PLAIN, 12), UiStyle.TEXT);
        monthLabel.setHorizontalAlignment(SwingConstants.CENTER);

        RoundedPanel monthBox = new RoundedPanel(new BorderLayout(),
            UiStyle.BACKGROUND, UiStyle.DIVIDER, 28);
        monthBox.setPreferredSize(new Dimension(250, 30));
        monthBox.add(monthLabel, BorderLayout.CENTER);

        add(previousButton);
        add(monthBox);
        add(nextButton);
    }

    private JButton createArrow(String symbol, String name) {
        JButton button = new JButton(symbol);
        button.setPreferredSize(new Dimension(20, 30));
        button.setFont(new Font("Dialog", Font.PLAIN, 14));
        button.setForeground(UiStyle.TEXT);
        button.setContentAreaFilled(false);
        button.setBorder(BorderFactory.createEmptyBorder());
        button.setFocusPainted(false);
        button.getAccessibleContext().setAccessibleName(name);
        button.addActionListener(this);
        return button;
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        if (event.getSource() == previousButton) {
            selectedMonth = selectedMonth.minusMonths(1);
        } else if (event.getSource() == nextButton) {
            selectedMonth = selectedMonth.plusMonths(1);
        }
        monthLabel.setText(selectedMonth.format(MONTH_FORMAT));
    }

    public YearMonth getSelectedMonth() {
        return selectedMonth;
=======
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class MonthSelectorPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    // Dimensions
    private static final int MONTH_WIDTH = 250;
    private static final int CONTROL_HEIGHT = 30;
    private static final int ARROW_BUTTON_WIDTH = 20;

    // Colors
    private static final Color TEXT_COLOR = new Color(0xF5F7F8);
    private static final Color BORDER_COLOR = new Color(0x555B5D);
    private static final Color MONTH_BACKGROUND = new Color(0x151719);
    private static final Font MONTH_FONT = new Font("Inter", Font.BOLD, 12);
    private static final DateTimeFormatter MONTH_FORMATTER =
        DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);
    private YearMonth selectedMonth = YearMonth.now();
    private final JLabel monthLabel;
    private OverviewPanel overviewPanel;

    public MonthSelectorPanel() {
        setOpaque(false);
        setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
        setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));

        JButton previousMonthButton = createArrowButton(-1, "Previous month");
        monthLabel = new MonthLabel(selectedMonth.format(MONTH_FORMATTER));
        JButton nextMonthButton = createArrowButton(1, "Next month");

        add(previousMonthButton);
        add(monthLabel);
        add(nextMonthButton);
    }
    private JButton createArrowButton(int monthStep, String accessibleName) {
        JButton button = new JButton(new ArrowIcon(monthStep > 0));

        button.setPreferredSize(new Dimension(ARROW_BUTTON_WIDTH, CONTROL_HEIGHT));
        button.setForeground(TEXT_COLOR);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.getAccessibleContext().setAccessibleName(accessibleName);

        button.addActionListener(event -> changeMonth(monthStep));
        return button;
    }
    private void changeMonth(int months) {
        selectedMonth = selectedMonth.plusMonths(months);
        monthLabel.setText(selectedMonth.format(MONTH_FORMATTER));

        if (overviewPanel != null) {
            overviewPanel.setSelectedMonth(selectedMonth);
        }
    }

    public void setOverviewPanel(OverviewPanel overviewPanel) {
        this.overviewPanel = overviewPanel;

        if (overviewPanel != null) {
            overviewPanel.setSelectedMonth(selectedMonth);
        }
    }

    public YearMonth getSelectedMonth() {
        return selectedMonth;
    }
    private static class MonthLabel extends JLabel {

        private static final long serialVersionUID = 1L;
        private MonthLabel(String text) {
            super(text, SwingConstants.CENTER);
            setPreferredSize(new Dimension(MONTH_WIDTH, CONTROL_HEIGHT));
            setFont(MONTH_FONT);
            setForeground(TEXT_COLOR);
            setOpaque(false);
        }
        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );
            double arc = getHeight() - 2;
            RoundRectangle2D shape = new RoundRectangle2D.Double(
                1, 1, getWidth() - 2, getHeight() - 2, arc, arc
            );
            g2.setColor(MONTH_BACKGROUND);
            g2.fill(shape);
            g2.setColor(BORDER_COLOR);
            g2.setStroke(new BasicStroke(2f));
            g2.draw(shape);
            g2.dispose();

            super.paintComponent(graphics);
        }
    }

    private static class ArrowIcon implements Icon {
        private static final int WIDTH = 10;
        private static final int HEIGHT = 14;
        private final boolean pointsRight;
        private ArrowIcon(boolean pointsRight) {
            this.pointsRight = pointsRight;
        }
        @Override
        public int getIconWidth() {
            return WIDTH;
        }
        @Override
        public int getIconHeight() {
            return HEIGHT;
        }
        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );
            g2.setColor(component.getForeground());

            int baseX = pointsRight ? x : x + WIDTH - 1;
            int tipX = pointsRight ? x + WIDTH - 1 : x;

            g2.fillPolygon(
                new int[] {baseX, tipX, baseX},
                new int[] {y, y + HEIGHT / 2, y + HEIGHT - 1},
                3
            );
            g2.dispose();
        }
>>>>>>> branch 'main' of https://github.com/DuarteCavalcanti/FinanceControl.git
    }
}
