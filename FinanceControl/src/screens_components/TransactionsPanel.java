package screens_components;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;

import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JToggleButton;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import model.Transaction;
import model.TransactionType;

public class TransactionsPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private DefaultTableModel tableModel;
    private JTable transactionsTable;

    private ArrayList<Transaction> transactions;
    private ArrayList<Transaction> displayedTransactions;

    private TransactionType selectedType;

    public TransactionsPanel() {
        transactions = new ArrayList<Transaction>();
        displayedTransactions = new ArrayList<Transaction>();

        selectedType = null;

        setLayout(new BorderLayout(0, 12));

        JPanel topPanel = new JPanel(new GridLayout(2, 1));

        JLabel headingLabel = new JLabel("Transactions");
        topPanel.add(headingLabel);

        JPanel filtersPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT)
        );

        JToggleButton allFilterButton =
            new JToggleButton("All", true);

        JToggleButton incomeFilterButton =
            new JToggleButton("Income");

        JToggleButton expensesFilterButton =
            new JToggleButton("Expenses");

        JToggleButton investmentsFilterButton =
            new JToggleButton("Investments");

        ButtonGroup filterGroup = new ButtonGroup();

        filterGroup.add(allFilterButton);
        filterGroup.add(incomeFilterButton);
        filterGroup.add(expensesFilterButton);
        filterGroup.add(investmentsFilterButton);

        filtersPanel.add(allFilterButton);
        filtersPanel.add(incomeFilterButton);
        filtersPanel.add(expensesFilterButton);
        filtersPanel.add(investmentsFilterButton);

        topPanel.add(filtersPanel);
        add(topPanel, BorderLayout.NORTH);

        String[] columnNames = {
            "Date",
            "Description",
            "Category",
            "Amount"
        };

        tableModel = new DefaultTableModel(columnNames, 0) {

            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        transactionsTable = new JTable(tableModel);

        transactionsTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        transactionsTable.setFillsViewportHeight(true);

        transactionsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {

                if (e.getButton() != MouseEvent.BUTTON1) {
                    return;
                }

                int viewRow =
                    transactionsTable.rowAtPoint(e.getPoint());

                if (viewRow < 0) {
                    return;
                }

                int modelRow =
                    transactionsTable.convertRowIndexToModel(
                        viewRow
                    );

                Transaction transaction =
                    displayedTransactions.get(modelRow);

                TransactionDetailsDialog dialog =
                    new TransactionDetailsDialog();

                dialog.setTransaction(transaction);
                dialog.setLocationRelativeTo(TransactionsPanel.this);
                dialog.setVisible(true);
            }
        });

        JScrollPane scrollPane = new JScrollPane(
            transactionsTable
        );

        add(scrollPane, BorderLayout.CENTER);

        allFilterButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                selectedType = null;
                updateTable();
            }
        });

        incomeFilterButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                selectedType = TransactionType.INCOME;
                updateTable();
            }
        });

        expensesFilterButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                selectedType = TransactionType.EXPENSE;
                updateTable();
            }
        });

        investmentsFilterButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                selectedType = TransactionType.INVESTMENT;
                updateTable();
            }
        });
    }

    public void loadTransactions(ArrayList<Transaction> transactions) {
        this.transactions = new ArrayList<Transaction>(transactions);
        updateTable();
    }

    private void updateTable() {
        tableModel.setRowCount(0);
        displayedTransactions.clear();

        DateTimeFormatter dateFormatter =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

        NumberFormat currencyFormatter =
            NumberFormat.getCurrencyInstance(
                Locale.forLanguageTag("pt-BR")
            );

        for (Transaction transaction : transactions) {

            if (selectedType == null
                    || transaction.getType() == selectedType) {

                String category = transaction.getCategory();

                if (category == null) {
                    category = "";
                }

                Object[] row = {
                    transaction.getDate().format(dateFormatter),
                    transaction.getDescription(),
                    category,
                    currencyFormatter.format(transaction.getAmount())
                };

                displayedTransactions.add(transaction);
                tableModel.addRow(row);
            }
        }
    }
}