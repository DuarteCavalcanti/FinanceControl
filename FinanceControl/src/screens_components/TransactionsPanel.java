package screens_components;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JToggleButton;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class TransactionsPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private ButtonGroup filterGroup;
    private DefaultTableModel tableModel;
    private JTable transactionsTable;

    public TransactionsPanel() {
        setLayout(new BorderLayout(0, 12));

        // Section heading and filters.
        JPanel topPanel = new JPanel(new GridLayout(3, 1));

        JLabel headingLabel = new JLabel(
            "No transactions this month"
        );
        topPanel.add(headingLabel);

        JLabel subtitleLabel = new JLabel(
            "Add a transaction to get started."
        );
        topPanel.add(subtitleLabel);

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

        // Only one filter can be selected at a time.
        filterGroup = new ButtonGroup();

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

        // Empty, read-only transaction table.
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

        JScrollPane scrollPane = new JScrollPane(
            transactionsTable
        );

        add(scrollPane, BorderLayout.CENTER);
    }
}
