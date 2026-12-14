package screens_components;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

import model.Transaction;
import model.TransactionType;

import service.InvestmentSummary;
import service.TransactionService;

public class InvestmentsPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Font SECTION_FONT = new Font("Inter", Font.BOLD, 26);
    private static final Font VALUE_FONT = new Font("Inter", Font.BOLD, 17);
    private final SummaryCardPanel monthlyCard = new SummaryCardPanel(
        "Monthly contribution", "", "/icons_summarycards/InvestmentIIcon.png");
    private final SummaryCardPanel shareCard = new SummaryCardPanel(
        "Share of income", "", "/icons_summarycards/IncomeIcon.png");
    private final SummaryCardPanel countCard = new SummaryCardPanel(
        "Investments made", "", "/icons_summarycards/InvestmentsCoinIcon.png");
    private final JLabel subtitle = UiStyle.label("", UiStyle.BODY, UiStyle.MUTED);
    private final JPanel distribution = UiStyle.panel(new GridLayout(0, 1, 0, 12));
    private final TransactionsPanel history = new TransactionsPanel(true);
    private final JScrollPane scroll = new JScrollPane();

    public InvestmentsPanel() {
        super(new BorderLayout());
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));

        JPanel sections = UiStyle.panel(new BorderLayout(0, 32));
        sections.setBorder(BorderFactory.createEmptyBorder(56, 0, 48, 0));
        sections.add(createSummary(), BorderLayout.NORTH);
        sections.add(createDestinationSection(), BorderLayout.CENTER);
        sections.add(history, BorderLayout.SOUTH);

        configureScroll(sections);
        add(scroll, BorderLayout.CENTER);
        loadTransactions(new Transaction[0], YearMonth.now());
    }

    private void configureScroll(JPanel sections) {
        // A altura acompanha a lista e a largura acompanha a janela.
        JPanel page = new JPanel(new BorderLayout()) {
            private static final long serialVersionUID = 1L;

            @Override
            public Dimension getPreferredSize() {
                return new Dimension(0, sections.getPreferredSize().height);
            }
        };
        page.setOpaque(false);
        page.add(sections, BorderLayout.NORTH);
        scroll.setViewportView(page);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(32);
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(9, 0));
        scroll.getVerticalScrollBar().setUI(new InvestmentScrollBar());
    }

    @Override
    public void doLayout() {
        super.doLayout();
        if (scroll.getWidth() > 1280) {
            scroll.setBounds((getWidth() - 1280) / 2, 0, 1280, getHeight());
        }
    }

    private JPanel createSummary() {
        JPanel cards = UiStyle.panel(new GridLayout(1, 3, 22, 0));
        cards.setPreferredSize(new Dimension(0, 128));
        cards.add(monthlyCard);
        cards.add(shareCard);
        cards.add(countCard);

        JPanel summary = UiStyle.panel(new BorderLayout(0, 54));
        summary.add(UiStyle.label("Investments", new Font("Inter", Font.BOLD, 38),
            UiStyle.TEXT), BorderLayout.NORTH);
        summary.add(cards, BorderLayout.CENTER);
        return summary;
    }

    private JPanel createDestinationSection() {
        RoundedPanel section = new RoundedPanel(new BorderLayout(0, 28),
            UiStyle.BACKGROUND, UiStyle.BORDER, 30);
        section.setBorder(BorderFactory.createEmptyBorder(18, 26, 32, 26));
        JPanel heading = UiStyle.panel(new BorderLayout(0, 4));
        heading.add(UiStyle.label("Contributions by destination", SECTION_FONT, UiStyle.TEXT),
            BorderLayout.NORTH);
        heading.add(subtitle, BorderLayout.CENTER);
        section.add(heading, BorderLayout.NORTH);
        section.add(distribution, BorderLayout.CENTER);
        return section;
    }

    void setDetailsListener(TransactionDetailsListener listener) {
        history.setDetailsListener(listener);
    }

    public void loadTransactions(Transaction[] transactions, YearMonth month) {
        InvestmentSummary summary = new InvestmentSummary(transactions);
        TransactionService service = new TransactionService();
        double income = service.calculateTotal(transactions, TransactionType.INCOME);

        monthlyCard.setAmountText(UiStyle.currency(summary.getTotal()));
        countCard.setAmountText(String.valueOf(summary.getInvestmentCount()));
        // Sem receita no mês, não é possível calcular a porcentagem da renda.
        if (income > 0) {
            double percent = summary.getTotal() * 100 / income;
            shareCard.setAmountText(String.format("%.1f%%", percent));
        } else {
            shareCard.setAmountText("\u2014");
        }

        String monthName = month.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        subtitle.setText("Distribution of " + monthName + " contributions.");
        history.loadTransactions(transactions);
        showDistribution(summary);
    }

    private void showDistribution(InvestmentSummary summary) {
        distribution.removeAll();
        if (summary.getCategoryCount() == 0) {
            JLabel empty = UiStyle.label("No contributions this month.", UiStyle.BODY, UiStyle.MUTED);
            empty.setHorizontalAlignment(SwingConstants.CENTER);
            empty.setPreferredSize(new Dimension(0, 46));
            distribution.add(empty);
        } else {
            double total = summary.getTotal();
            int valueWidth = getFontMetrics(VALUE_FONT).stringWidth(UiStyle.currency(total)) + 12;
            for (int i = 0; i < summary.getCategoryCount(); i++) {
                double amount = summary.getAmount(i);
                // A barra usa o total investido como base, não a renda do mês.
                double share = amount / total;
                distribution.add(createRow(summary.getCategory(i), amount, share, valueWidth));
            }
        }
        distribution.revalidate();
        distribution.repaint();
    }

    private JPanel createRow(String category, double amount, double share, int valueWidth) {
        JPanel row = UiStyle.panel(new BorderLayout(24, 0));
        row.setPreferredSize(new Dimension(0, 46));
        JLabel name = UiStyle.label(category, UiStyle.BODY, UiStyle.TEXT);
        name.setHorizontalAlignment(SwingConstants.CENTER);
        name.setPreferredSize(new Dimension(190, 0));
        row.add(name, BorderLayout.WEST);
        row.add(new ContributionBar(share), BorderLayout.CENTER);

        JPanel details = UiStyle.panel(new BorderLayout(16, 0));
        JLabel value = UiStyle.label(UiStyle.currency(amount), VALUE_FONT, UiStyle.TEXT);
        value.setPreferredSize(new Dimension(valueWidth, 0));
        details.add(value, BorderLayout.CENTER);
        long tenths = Math.round(share * 1000);
        String percent;
        if (tenths % 10 == 0) {
            percent = tenths / 10 + "%";
        } else {
            percent = String.format("%.1f%%", tenths / 10.0);
        }
        JLabel percentage = UiStyle.label(percent, UiStyle.BODY, UiStyle.MUTED);
        percentage.setPreferredSize(new Dimension(72, 0));
        percentage.setHorizontalAlignment(SwingConstants.RIGHT);
        details.add(percentage, BorderLayout.EAST);
        row.add(details, BorderLayout.EAST);
        return row;
    }
}
