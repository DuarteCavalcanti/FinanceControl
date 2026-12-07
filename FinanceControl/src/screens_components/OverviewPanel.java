package screens_components;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import model.Transaction;
import model.TransactionType;
import repository.TransactionRepository;
import service.TransactionService;

public class OverviewPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private JButton newTransactionButton;

    private SummaryCardPanel balanceCard;
    private SummaryCardPanel incomeCard;
    private SummaryCardPanel expensesCard;
    private SummaryCardPanel investmentsCard;

    private TransactionsPanel transactionsPanel;

    private TransactionRepository transactionRepository;
    private TransactionService transactionService;

    public OverviewPanel() {
        setLayout(new BorderLayout(0, 16));

        transactionRepository = new TransactionRepository();
        transactionService = new TransactionService();

        JPanel topPanel = new JPanel(new BorderLayout(0, 16));
        add(topPanel, BorderLayout.NORTH);

        transactionsPanel = new TransactionsPanel();
        add(transactionsPanel, BorderLayout.CENTER);

        JPanel headerPanel = new JPanel(new BorderLayout());
        topPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel titlePanel = new JPanel(new GridLayout(2, 1));

        JLabel titleLabel = new JLabel("Overview");
        titlePanel.add(titleLabel);

        JLabel subtitleLabel = new JLabel(
            "Your month, made clearer."
        );
        titlePanel.add(subtitleLabel);

        headerPanel.add(titlePanel, BorderLayout.WEST);

        newTransactionButton = new JButton("New transaction");
        headerPanel.add(newTransactionButton, BorderLayout.EAST);

        newTransactionButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                NewTransactionDialog dialog =
                    new NewTransactionDialog();

                dialog.setTransactionRepository(
                    transactionRepository
                );

                dialog.setLocationRelativeTo(OverviewPanel.this);
                dialog.setVisible(true);

                updateOverview();
            }
        });

        JPanel summaryPanel = new JPanel(
            new GridLayout(1, 4, 12, 0)
        );

        summaryPanel.setPreferredSize(new Dimension(0, 120));
        topPanel.add(summaryPanel, BorderLayout.CENTER);

        balanceCard = new SummaryCardPanel(
            "Monthly balance",
            "View Performance"
        );
        summaryPanel.add(balanceCard);

        incomeCard = new SummaryCardPanel(
            "Income",
            "View Income"
        );
        summaryPanel.add(incomeCard);

        expensesCard = new SummaryCardPanel(
            "Expenses",
            "View Expenses"
        );
        summaryPanel.add(expensesCard);

        investmentsCard = new SummaryCardPanel(
            "Investments",
            "View Investments"
        );
        summaryPanel.add(investmentsCard);

        updateOverview();
    }

    private void updateOverview() {

        ArrayList<Transaction> transactions =
            transactionRepository.getAll();

        transactionsPanel.loadTransactions(transactions);

        BigDecimal income = transactionService.calculateTotal(
            transactions,
            TransactionType.INCOME
        );

        BigDecimal expenses = transactionService.calculateTotal(
            transactions,
            TransactionType.EXPENSE
        );

        BigDecimal investments = transactionService.calculateTotal(
            transactions,
            TransactionType.INVESTMENT
        );

        BigDecimal balance =
            transactionService.calculateBalance(transactions);

        NumberFormat currencyFormatter =
            NumberFormat.getCurrencyInstance(
                Locale.forLanguageTag("pt-BR")
            );

        incomeCard.setAmountText(
            currencyFormatter.format(income)
        );

        expensesCard.setAmountText(
            currencyFormatter.format(expenses)
        );

        investmentsCard.setAmountText(
            currencyFormatter.format(investments)
        );

        balanceCard.setAmountText(
            currencyFormatter.format(balance)
        );
    }
}