package ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import screens_components.NewTransactionDialog;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class OverviewPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private JButton newTransactionButton;

    private SummaryCardPanel balanceCard;
    private SummaryCardPanel incomeCard;
    private SummaryCardPanel expensesCard;
    private SummaryCardPanel investmentsCard;

    public OverviewPanel() {
        setLayout(new BorderLayout(0, 16));

        // Groups the page header and summary cards.
        JPanel topPanel = new JPanel(new BorderLayout(0, 16));
        add(topPanel, BorderLayout.NORTH);
        
        TransactionsPanel transactionsPanel = new TransactionsPanel();

        add(transactionsPanel, BorderLayout.CENTER);

        // Page header.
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

        newTransactionButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                NewTransactionDialog dialog = new NewTransactionDialog();

                dialog.setLocationRelativeTo(OverviewPanel.this);

                dialog.setVisible(true);
            }
        });

        headerPanel.add(newTransactionButton, BorderLayout.EAST);

        // Four equally sized summary cards.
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
    }
}
