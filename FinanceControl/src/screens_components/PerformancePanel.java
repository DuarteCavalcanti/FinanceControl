package screens_components;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.text.NumberFormat;
import java.time.YearMonth;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import model.Transaction;
import model.TransactionType;
import repository.TransactionRepository;
import service.TransactionService;

public class PerformancePanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final TransactionRepository repository;
    private final TransactionService service = new TransactionService();

    private YearMonth selectedMonth = YearMonth.now();

    private final JLabel balanceValue = createValueLabel();
    private final JLabel committedValue = createValueLabel();
    private final JLabel availableValue = createValueLabel();

    private final WaterfallChart chart = new WaterfallChart();

    private final NumberFormat currency =
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

    private final NumberFormat percent =
        NumberFormat.getNumberInstance(Locale.forLanguageTag("pt-BR"));

    public PerformancePanel(int userId) {

        super(new BorderLayout());

        repository = new TransactionRepository(userId);

        setOpaque(false);

        setBorder(BorderFactory.createEmptyBorder(45, 24, 45, 24));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Performance", JLabel.CENTER);
        title.setFont(new Font("Inter", Font.BOLD, 38));
        title.setForeground(UiStyle.TEXT);
        title.setAlignmentX(0.5f);
        title.setMaximumSize(new Dimension(Integer.MAX_VALUE, title.getPreferredSize().height));

        JLabel subtitle = new JLabel("Understand your financial performance.", JLabel.CENTER);
        subtitle.setFont(new Font("Inter", Font.BOLD, 18));
        subtitle.setForeground(UiStyle.MUTED);
        subtitle.setAlignmentX(0.5f);
        subtitle.setMaximumSize(new Dimension(Integer.MAX_VALUE, subtitle.getPreferredSize().height));

        content.add(title);
        content.add(Box.createVerticalStrut(5));
        content.add(subtitle);
        content.add(Box.createVerticalStrut(30));

        JPanel cards = new JPanel(new GridLayout(1, 3, 18, 0));
        cards.setOpaque(false);
        cards.setPreferredSize(new Dimension(0, 125));
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 125));

        cards.add(createCard("Balance for the month", balanceValue, UiStyle.GREEN));
        cards.add(createCard("Committed income", committedValue, UiStyle.ERROR));
        cards.add(createCard("Available after transactions", availableValue, UiStyle.PURPLE));

        content.add(cards);
        content.add(Box.createVerticalStrut(30));

        JPanel chartPanel = new JPanel(new BorderLayout(0, 15));
        chartPanel.setBackground(new Color(0x1B201E));
        chartPanel.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));

        JLabel chartTitle = new JLabel("Monthly financial performance");
        chartTitle.setFont(new Font("Inter", Font.BOLD, 20));
        chartTitle.setForeground(UiStyle.TEXT);

        chartPanel.add(chartTitle, BorderLayout.NORTH);
        chartPanel.add(chart, BorderLayout.CENTER);

        content.add(chartPanel);

        add(content, BorderLayout.CENTER);

        percent.setMaximumFractionDigits(1);

        updatePerformance();
    }

    private JLabel createValueLabel() {

        JLabel label = new JLabel("R$ 0,00");

        label.setFont(new Font("Inter", Font.BOLD, 25));
        label.setForeground(UiStyle.TEXT);

        return label;
    }

    private JPanel createCard(String title, JLabel value, Color accent) {

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(new Color(0x202522));

        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0x343A37)),
            BorderFactory.createEmptyBorder(20, 18, 20, 18)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Inter", Font.PLAIN, 14));
        titleLabel.setForeground(UiStyle.MUTED);

        value.setForeground(accent);

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(18));
        card.add(value);

        return card;
    }

    public void setSelectedMonth(YearMonth selectedMonth) {

        if (selectedMonth == null) {
            throw new IllegalArgumentException("Select a month.");
        }

        this.selectedMonth = selectedMonth;

        updatePerformance();
    }

    private void updatePerformance() {

        try {

            Transaction[] transactions = service.filterByMonth(
                repository.getAll(),
                selectedMonth.getMonthValue(),
                selectedMonth.getYear()
            );

            double income = service.calculateTotal(
                transactions, TransactionType.INCOME
            );

            double expenses = service.calculateTotal(
                transactions, TransactionType.EXPENSE
            );

            double investments = service.calculateTotal(
                transactions, TransactionType.INVESTMENT
            );

            double balance = service.calculateBalance(transactions);

            double committed = 0;
            double available = 0;

            if (income > 0) {

                committed = ((expenses + investments) / income) * 100;

                available = (balance / income) * 100;
            }

            balanceValue.setText(currency.format(balance));
            committedValue.setText(percent.format(committed) + "%");
            availableValue.setText(percent.format(available) + "%");

            chart.setValues(income, expenses, investments, balance);

        } catch (IllegalStateException exception) {

            JOptionPane.showMessageDialog(
                this,
                exception.getMessage(),
                "Performance",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}


class WaterfallChart extends JPanel {
    private static final long serialVersionUID = 1L;

    private double income;
    private double expenses;
    private double investments;
    private double balance;

    private final Color[] colors = {
        UiStyle.GREEN,
        UiStyle.ERROR,
        UiStyle.PURPLE,
        UiStyle.GREEN
    };

    private final String[] labels = {
        "Income",
        "Expenses",
        "Investments",
        "Balance"
    };

    public WaterfallChart() {
        setOpaque(false);
        setPreferredSize(new Dimension(600, 300));
    }

    public void setValues(double income, double expenses,
                          double investments, double balance) {
        this.income = income;
        this.expenses = expenses;
        this.investments = investments;
        this.balance = balance;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        int width = getWidth();
        int height = getHeight();

        int left = 55;
        int right = width - 25;
        int top = 35;
        int bottom = height - 55;

        double afterExpenses = income - expenses;
        double afterInvestments = afterExpenses - investments;

        double min = Math.min(0, Math.min(afterExpenses,
            Math.min(afterInvestments, balance)));

        double max = Math.max(0, Math.max(income,
            Math.max(afterExpenses,
            Math.max(afterInvestments, balance))));

        if (max == min) {
            max = 1;
        }

        double range = max - min;
        double scale = (bottom - top) / range;

        int zeroY = bottom - (int) ((0 - min) * scale);

        g.setColor(new Color(0x454B48));
        g.drawLine(left, zeroY, right, zeroY);

        double[] starts = {
            0,
            income,
            afterExpenses,
            0
        };

        double[] ends = {
            income,
            afterExpenses,
            afterInvestments,
            balance
        };

        double[] values = {
            income,
            expenses,
            investments,
            balance
        };

        int barWidth = 65;
        int space = (right - left) / 4;

        for (int i = 0; i < 4; i++) {
            int x = left + space * i + (space - barWidth) / 2;

            int y1 = bottom - (int) ((starts[i] - min) * scale);
            int y2 = bottom - (int) ((ends[i] - min) * scale);

            int y = Math.min(y1, y2);
            int barHeight = Math.max(3, Math.abs(y2 - y1));

            g.setColor(colors[i]);
            g.fillRoundRect(x, y, barWidth, barHeight, 10, 10);

            g.setFont(new Font("Inter", Font.PLAIN, 12));
            g.setColor(UiStyle.MUTED);

            int labelWidth = g.getFontMetrics().stringWidth(labels[i]);
            g.drawString(
                labels[i],
                x + (barWidth - labelWidth) / 2,
                height - 20
            );

            g.setFont(new Font("Inter", Font.BOLD, 11));
            g.setColor(UiStyle.TEXT);

            String valueText = String.format(
                Locale.forLanguageTag("pt-BR"),
                "R$ %.0f",
                values[i]
            );

            int valueWidth = g.getFontMetrics().stringWidth(valueText);
            int valueY = y - 8;

            if (valueY < 15) {
                valueY = y + barHeight + 15;
            }

            g.drawString(
                valueText,
                x + (barWidth - valueWidth) / 2,
                valueY
            );
        }

        g.dispose();
    }
}
