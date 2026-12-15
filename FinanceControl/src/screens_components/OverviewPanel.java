package screens_components;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.YearMonth;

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

public class OverviewPanel extends JPanel implements ActionListener, TransactionDetailsListener {
    private static final long serialVersionUID = 1L;
    private static final int MAX_WIDTH = 1280;
    private static final int VERTICAL_PADDING = 64;
    private static final int SIDE_PADDING = 24;

    private final TransactionRepository repository;
    private final InvestmentsPanel investmentsPanel;
    private final CostOfLivingPanel costOfLivingPanel;
    private final TransactionService service = new TransactionService();

    private final SummaryCardPanel balanceCard = new SummaryCardPanel("Monthly balance", "View Performance");
    private final SummaryCardPanel incomeCard = new SummaryCardPanel("Income", "View Income");
    private final SummaryCardPanel expensesCard = new SummaryCardPanel("Expenses", "View Expenses");
    private final SummaryCardPanel investmentsCard = new SummaryCardPanel("Investments", "View Investments");
    private final TransactionsPanel transactionsPanel = new TransactionsPanel();
    private final JPanel dashboard = UiStyle.panel(new BorderLayout(0, 30));

    private YearMonth selectedMonth = YearMonth.now();

    public OverviewPanel() {
        this(0, null, null);
    }

    public OverviewPanel(int userId) {
        this(userId, null, null);
    }

    public OverviewPanel(int userId, InvestmentsPanel investmentsPanel) {
        this(userId, investmentsPanel, null);
    }

    public OverviewPanel(int userId, InvestmentsPanel investmentsPanel, CostOfLivingPanel costOfLivingPanel) {
        super(new BorderLayout());
        this.investmentsPanel = investmentsPanel;
        this.costOfLivingPanel = costOfLivingPanel;
        this.repository = new TransactionRepository(userId);

        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(
            VERTICAL_PADDING, SIDE_PADDING, VERTICAL_PADDING, SIDE_PADDING
        ));

        JPanel top = UiStyle.panel(new BorderLayout(0, 28));
        top.add(createHeader(), BorderLayout.NORTH);
        top.add(createSummary(), BorderLayout.CENTER);
        dashboard.add(top, BorderLayout.NORTH);

        transactionsPanel.setDetailsListener(this);
        if (investmentsPanel != null) {
            investmentsPanel.setDetailsListener(this);
        }

        dashboard.add(transactionsPanel, BorderLayout.CENTER);
        add(dashboard, BorderLayout.CENTER);

        updateOverview();
    }

    @Override
    public void doLayout() {
        super.doLayout();
        int extraWidth = dashboard.getWidth() - MAX_WIDTH;
        if (extraWidth > 0) {
            dashboard.setBounds(
                dashboard.getX() + extraWidth / 2,
                dashboard.getY(),
                MAX_WIDTH,
                dashboard.getHeight()
            );
        }
    }

    private JPanel createHeader() {
        JPanel header = UiStyle.panel(new BorderLayout(16, 0));

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));

        JLabel title = UiStyle.label("Overview", new Font("Inter", Font.BOLD, 38), UiStyle.TEXT);
        JLabel subtitle = UiStyle.label("Your month, made clearer.", new Font("Inter", Font.BOLD, 20), UiStyle.MUTED);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        titles.add(title);
        titles.add(Box.createVerticalStrut(4));
        titles.add(subtitle);
        header.add(titles, BorderLayout.WEST);

        RoundedButton button = new RoundedButton("New transaction", UiStyle.ACTION, UiStyle.ACTION_TEXT, null, 26);
        button.setIcon(UiStyle.icon("/icons_summarycards/AddTransactionIcon.png"));
        button.setIconTextGap(24);
        button.setPreferredSize(new Dimension(233, 49));
        button.setFont(new Font("Inter Medium", Font.PLAIN, 17));
        button.addActionListener(this);

        JPanel buttonPanel = UiStyle.panel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonPanel.add(button);
        header.add(buttonPanel, BorderLayout.EAST);
        return header;
    }

    private JPanel createSummary() {
        JPanel cards = UiStyle.panel(new GridLayout(1, 4, 18, 0));
        cards.setPreferredSize(new Dimension(0, 128));
        cards.add(balanceCard);
        cards.add(incomeCard);
        cards.add(expensesCard);
        cards.add(investmentsCard);
        return cards;
    }

    public void addInvestmentsListener(ActionListener listener) {
        investmentsCard.addDetailsListener(listener);
    }

    public void addExpensesListener(ActionListener listener) {
        expensesCard.addDetailsListener(listener);
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        openForm(null);
        updateOverview();
    }

    private void openForm(Transaction transaction) {
        NewTransactionDialog dialog = new NewTransactionDialog(transaction);
        dialog.setTransactionRepository(repository);
        DialogBackdrop.show(this, dialog);
    }

    @Override
    public void showTransactionDetails(Transaction transaction) {
        TransactionDetailsDialog dialog = new TransactionDetailsDialog();
        dialog.setTransaction(transaction);
        DialogBackdrop.show(this, dialog);

        if (dialog.isEditRequested()) {
            openForm(transaction);
        } else if (dialog.isDeleteConfirmed()) {
            try {
                repository.delete(transaction.getId());
            } catch (IllegalStateException exception) {
                JOptionPane.showMessageDialog(this, exception.getMessage());
            }
        } else {
            return;
        }
        updateOverview();
    }

    public void setSelectedMonth(YearMonth selectedMonth) {
        if (selectedMonth == null) {
            throw new IllegalArgumentException("Select a month.");
        }
        this.selectedMonth = selectedMonth;
        updateOverview();
    }

    private void updateOverview() {
        try {
            // As telas recebem os mesmos lançamentos do mês selecionado.
            Transaction[] transactions = service.filterByMonth(
                repository.getAll(), selectedMonth.getMonthValue(), selectedMonth.getYear()
            );
            transactionsPanel.loadTransactions(transactions);

            if (investmentsPanel != null) {
                investmentsPanel.loadTransactions(transactions, selectedMonth);
            }
            if (costOfLivingPanel != null) {
                costOfLivingPanel.loadTransactions(transactions, selectedMonth);
            }

            double income = service.calculateTotal(transactions, TransactionType.INCOME);
            double expenses = service.calculateTotal(transactions, TransactionType.EXPENSE);
            double investments = service.calculateTotal(transactions, TransactionType.INVESTMENT);

            balanceCard.setAmountText(UiStyle.currency(service.calculateBalance(transactions)));
            incomeCard.setAmountText(UiStyle.currency(income));
            expensesCard.setAmountText(UiStyle.currency(expenses));
            investmentsCard.setAmountText(UiStyle.currency(investments));
        } catch (IllegalStateException exception) {
            JOptionPane.showMessageDialog(this, exception.getMessage());
        }
    }
}