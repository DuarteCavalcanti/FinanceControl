package main_screens;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class DashboardFramepage extends JFrame {
    private static final long serialVersionUID = 1L;

    private static final Color BACKGROUND = new Color(17, 20, 21);
    private static final Color PANEL = new Color(23, 26, 27);
    private static final Color BORDER = new Color(48, 53, 54);
    private static final Color TEXT = new Color(235, 237, 237);
    private static final Color MUTED = new Color(160, 166, 167);
    private static final Color CORAL = new Color(255, 105, 91);
    private static final Color LIME = new Color(174, 224, 45);

    private final FinanceServicepage finance = new FinanceServicepage();
    private final JLabel monthLabel = new JLabel();
    private LocalDate selectedMonth = LocalDate.of(2026, 11, 1);
    private final DateTimeFormatter monthFormat = DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);
    private final JLabel totalValue = new JLabel();
    private final JLabel shareValue = new JLabel();
    private final JLabel largestValue = new JLabel();
    private final ExpenseChart expenseChart = new ExpenseChart();

    public DashboardFramepage() {
        setTitle("FinanceControl - Cost of living");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1170, 735);
        setMinimumSize(new Dimension(900, 620));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND);
        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);
        add(createMainArea(), BorderLayout.CENTER);
        updateDashboard();
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(185, 0));
        sidebar.setBackground(BACKGROUND);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel main = sectionLabel("MAIN");
        sidebar.add(main);
        sidebar.add(menuButton("⌂", "Overview", false));
        sidebar.add(Box.createVerticalStrut(22));
        sidebar.add(sectionLabel("ANALYSIS"));
        sidebar.add(menuButton("↗", "Performance", false));
        sidebar.add(menuButton("▤", "Investments", false));
        sidebar.add(menuButton("◷", "Cost of living", true));
        sidebar.add(Box.createVerticalGlue());
        return sidebar;
    }

    private JLabel sectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(MUTED);
        label.setFont(new Font("Arial", Font.PLAIN, 10));
        label.setBorder(new EmptyBorder(22, 18, 12, 0));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JButton menuButton(String icon, String text, boolean selected) {
        JButton button = new JButton(icon + "   " + text);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("Arial", Font.PLAIN, 12));
        button.setForeground(selected ? LIME : TEXT);
        button.setBackground(selected ? new Color(42, 55, 19) : BACKGROUND);
        button.setBorder(new EmptyBorder(9, 14, 9, 8));
        button.setFocusPainted(false);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JPanel createMainArea() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(BACKGROUND);
        main.add(createTopBar(), BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setBackground(BACKGROUND);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(28, 34, 30, 34));

        JLabel title = new JLabel("Cost of living");
        title.setForeground(TEXT);
        title.setFont(new Font("Arial", Font.BOLD, 23));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(title);
        content.add(Box.createVerticalStrut(36));

        JPanel cards = new JPanel(new GridLayout(1, 3, 14, 0));
        cards.setOpaque(false);
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        cards.add(createSummaryCard("↑", "Monthly expenses", totalValue, CORAL));
        cards.add(createSummaryCard("↓", "Share of income", shareValue, LIME));
        cards.add(createSummaryCard("◷", "Largest category", largestValue, new Color(205, 210, 210)));
        cards.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(cards);
        content.add(Box.createVerticalStrut(18));

        JPanel chartPanel = new JPanel(new BorderLayout());
        chartPanel.setBackground(PANEL);
        chartPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1, true),
            new EmptyBorder(10, 16, 14, 16)
        ));
        chartPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));
        chartPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel chartTitle = new JLabel("Expenses by category");
        chartTitle.setForeground(TEXT);
        chartTitle.setFont(new Font("Arial", Font.BOLD, 16));
        chartPanel.add(chartTitle, BorderLayout.NORTH);
        chartPanel.add(expenseChart, BorderLayout.CENTER);
        content.add(chartPanel);

        main.add(content, BorderLayout.CENTER);
        return main;
    }

    private JPanel createTopBar() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 7));
        top.setBackground(BACKGROUND);
        top.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));

        JButton previous = monthButton("‹");
        JButton next = monthButton("›");
        monthLabel.setForeground(TEXT);
        monthLabel.setHorizontalAlignment(SwingConstants.CENTER);
        monthLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        monthLabel.setPreferredSize(new Dimension(150, 22));
        monthLabel.setBorder(BorderFactory.createLineBorder(new Color(75, 80, 81), 1, true));

        previous.addActionListener(e -> {
            selectedMonth = selectedMonth.minusMonths(1);
            updateDashboard();
        });
        next.addActionListener(e -> {
            selectedMonth = selectedMonth.plusMonths(1);
            updateDashboard();
        });
        top.add(previous);
        top.add(monthLabel);
        top.add(next);
        return top;
    }

    private JButton monthButton(String text) {
        JButton button = new JButton(text);
        button.setForeground(TEXT);
        button.setBackground(BACKGROUND);
        button.setBorder(null);
        button.setFocusPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 18));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JPanel createSummaryCard(String icon, String description, JLabel value, Color iconColor) {
        JPanel card = new JPanel(new BorderLayout(12, 0));
        card.setBackground(PANEL);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1, true),
            new EmptyBorder(13, 16, 13, 12)
        ));

        JLabel iconLabel = new JLabel(icon, SwingConstants.CENTER);
        iconLabel.setForeground(iconColor);
        iconLabel.setFont(new Font("Arial", Font.PLAIN, 25));
        iconLabel.setPreferredSize(new Dimension(34, 42));
        card.add(iconLabel, BorderLayout.WEST);

        JPanel texts = new JPanel();
        texts.setOpaque(false);
        texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));
        JLabel descriptionLabel = new JLabel(description);
        descriptionLabel.setForeground(MUTED);
        descriptionLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        value.setForeground(TEXT);
        value.setFont(new Font("Arial", Font.BOLD, 17));
        texts.add(descriptionLabel);
        texts.add(Box.createVerticalStrut(5));
        texts.add(value);
        card.add(texts, BorderLayout.CENTER);
        return card;
    }

    private void updateDashboard() {
        monthLabel.setText(selectedMonth.format(monthFormat));
        totalValue.setText(String.format(Locale.US, "R$ %,.2f", finance.getTotalExpenses()));
        shareValue.setText(String.format(Locale.US, "%.1f%%", finance.getIncomeShare()));
        largestValue.setText(finance.getLargestCategory());
        expenseChart.repaint();
    }

    // Desenha as barras do gráfico usando os dados fornecidos pela lógica financeira.
    private class ExpenseChart extends JPanel {
        private static final long serialVersionUID = 1L;

        ExpenseChart() {
            setOpaque(false);
            setPreferredSize(new Dimension(500, 175));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            List<Expensepage> expenses = finance.getExpenses();
            double total = finance.getTotalExpenses();
            int rowHeight = 39;
            int barX = 145;
            int amountX = Math.max(barX + 260, getWidth() - 145);
            int barWidth = Math.max(100, amountX - barX - 80);

            for (int i = 0; i < expenses.size(); i++) {
                Expensepage expense = expenses.get(i);
                int y = 24 + i * rowHeight;
                int barY = y + 5;
                double percentage = total == 0 ? 0 : expense.getAmount() / total;

                g.setFont(new Font("Arial", Font.PLAIN, 11));
                g.setColor(TEXT);
                g.drawString(expense.getCategory(), 16, y + 16);

                g.setColor(new Color(51, 55, 56));
                g.fillRoundRect(barX, barY, barWidth, 12, 8, 8);
                g.setColor(CORAL);
                g.fillRoundRect(barX, barY, (int) (barWidth * percentage), 12, 8, 8);

                g.setColor(TEXT);
                String amount = String.format(Locale.US, "R$ %,.2f", expense.getAmount());
                g.drawString(amount, amountX, y + 16);
                g.setColor(MUTED);
                g.drawString(String.format(Locale.US, "%.0f%%", percentage * 100), getWidth() - 34, y + 16);

                if (i < expenses.size() - 1) {
                    g.setColor(new Color(39, 43, 44));
                    g.drawLine(16, y + 29, getWidth() - 4, y + 29);
                }
            }
            g.dispose();
        }
    }
}
