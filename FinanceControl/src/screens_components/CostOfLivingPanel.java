package screens_components;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.YearMonth;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import model.Transaction;
import model.TransactionType;

import service.CostOfLivingSummary;
import service.TransactionService;

public class CostOfLivingPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int MAX_WIDTH = 1280;

    private final SummaryCardPanel expensesCard = new SummaryCardPanel(
        "Monthly expenses", "", "/icons_summarycards/ExpensesIcon.png");
    private final SummaryCardPanel shareCard = new SummaryCardPanel(
        "Share of income", "", "/icons_summarycards/IncomeIcon.png");
    private final SummaryCardPanel largestCategoryCard = new SummaryCardPanel(
        "Largest category", "", null);

    private final JPanel categoriesBox = UiStyle.panel(new GridLayout(0, 1, 0, 14));
    private final JPanel content = UiStyle.panel(new BorderLayout(0, 32));

    public CostOfLivingPanel() {
        super(new BorderLayout());
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(56, 24, 48, 24));

        content.add(createTopSection(), BorderLayout.NORTH);
        content.add(createCategoriesSection(), BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        loadTransactions(new Transaction[0], YearMonth.now());
    }

    @Override
    public void doLayout() {
        super.doLayout();
        int sobra = content.getWidth() - MAX_WIDTH;
        if (sobra > 0) {
            content.setBounds(content.getX() + sobra / 2, content.getY(), MAX_WIDTH, content.getHeight());
        }
    }

    private JPanel createTopSection() {
        JLabel title = UiStyle.label("Cost of living", new Font("Inter", Font.BOLD, 38), UiStyle.TEXT);

        JPanel cards = UiStyle.panel(new GridLayout(1, 3, 22, 0));
        cards.setPreferredSize(new Dimension(0, 128));
        cards.add(expensesCard);
        cards.add(shareCard);
        cards.add(largestCategoryCard);

        JPanel top = UiStyle.panel(new BorderLayout(0, 40));
        top.add(title, BorderLayout.NORTH);
        top.add(cards, BorderLayout.CENTER);
        return top;
    }

    private JPanel createCategoriesSection() {
        RoundedPanel box = new RoundedPanel(new BorderLayout(0, 20),
            UiStyle.BACKGROUND, UiStyle.BORDER, 30);
        box.setBorder(BorderFactory.createEmptyBorder(24, 28, 28, 28));

        JLabel sectionTitle = UiStyle.label(
            "Expenses by category", new Font("Inter", Font.BOLD, 24), UiStyle.TEXT);
        box.add(sectionTitle, BorderLayout.NORTH);
        box.add(categoriesBox, BorderLayout.CENTER);
        return box;
    }

    public void loadTransactions(Transaction[] transactions, YearMonth month) {
        CostOfLivingSummary summary = new CostOfLivingSummary(transactions);
        TransactionService service = new TransactionService();

        double expenses = summary.getTotalExpenses();
        double income = service.calculateTotal(transactions, TransactionType.INCOME);

        expensesCard.setAmountText(UiStyle.currency(expenses));

        if (expenses == 0) {
            shareCard.setAmountText("00.0%");
        } else if (income > 0) {
            double porcentagem = (expenses * 100.0) / income;
            shareCard.setAmountText(String.format("%.1f%%", porcentagem));
        } else {
            shareCard.setAmountText("\u2014");
        }

        largestCategoryCard.setAmountText(summary.getLargestCategory());
        updateCategoriesList(summary);
    }

    private void updateCategoriesList(CostOfLivingSummary summary) {
        categoriesBox.removeAll();

        if (summary.getCategoryCount() == 0 || summary.getTotalExpenses() <= 0) {
            JLabel emptyLabel = UiStyle.label(
                "Your activity for this month will appear here.", UiStyle.BODY, UiStyle.MUTED);
            emptyLabel.setHorizontalAlignment(SwingConstants.CENTER);
            emptyLabel.setBorder(BorderFactory.createEmptyBorder(36, 0, 36, 0));
            categoriesBox.add(emptyLabel);
        } else {
            double total = summary.getTotalExpenses();
            for (int i = 0; i < summary.getCategoryCount(); i++) {
                String nomeCategoria = summary.getCategory(i);
                double valorCategoria = summary.getAmount(i);
                double proporcao = valorCategoria / total;
                categoriesBox.add(createCategoryRow(nomeCategoria, valorCategoria, proporcao));
            }
        }

        categoriesBox.revalidate();
        categoriesBox.repaint();
    }

    private JPanel createCategoryRow(String category, double amount, double share) {
        JPanel row = UiStyle.panel(new BorderLayout(24, 0));
        row.setPreferredSize(new Dimension(0, 42));

        JLabel nameLabel = UiStyle.label(category, UiStyle.BODY, UiStyle.TEXT);
        nameLabel.setPreferredSize(new Dimension(170, 0));
        row.add(nameLabel, BorderLayout.WEST);

        row.add(new ExpenseCategoryBar(share), BorderLayout.CENTER);

        JPanel right = UiStyle.panel(new BorderLayout(20, 0));
        JLabel amountLabel = UiStyle.label(
            UiStyle.currency(amount), new Font("Inter", Font.BOLD, 16), UiStyle.TEXT);
        amountLabel.setPreferredSize(new Dimension(120, 0));
        amountLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        right.add(amountLabel, BorderLayout.CENTER);

        int percent = (int) Math.round(share * 100.0);
        JLabel percentLabel = UiStyle.label(percent + "%", UiStyle.BODY, UiStyle.MUTED);
        percentLabel.setPreferredSize(new Dimension(50, 0));
        percentLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        right.add(percentLabel, BorderLayout.EAST);

        row.add(right, BorderLayout.EAST);
        return row;
    }
}