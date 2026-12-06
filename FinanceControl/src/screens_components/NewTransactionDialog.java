package screens_components;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SpinnerDateModel;

public class NewTransactionDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private JTextField descriptionField;
    private JTextField amountField;
    private JSpinner dateSpinner;
    private JComboBox<String> categoryComboBox;

    private JToggleButton expenseButton;
    private JToggleButton incomeButton;
    private JToggleButton investmentButton;

    private JButton saveButton;

    public NewTransactionDialog() {

        // Window settings.
        setTitle("Add transaction");
        setSize(480, 460);
        setModal(true);
        setResizable(false);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        // Main panel.
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(0, 20));
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        setContentPane(mainPanel);

        // Top section.
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BorderLayout(0, 16));
        mainPanel.add(topPanel, BorderLayout.NORTH);

        JPanel headingPanel = new JPanel();
        headingPanel.setLayout(new BorderLayout(0, 6));
        topPanel.add(headingPanel, BorderLayout.NORTH);

        JLabel titleLabel = new JLabel("Add transaction");
        headingPanel.add(titleLabel, BorderLayout.CENTER);

        JButton closeButton = new JButton("X");
        headingPanel.add(closeButton, BorderLayout.EAST);

        JLabel subtitleLabel = new JLabel(
            "Organize your transactions in a few steps."
        );

        headingPanel.add(subtitleLabel, BorderLayout.SOUTH);

        // Transaction type buttons.
        JPanel typePanel = new JPanel();
        typePanel.setLayout(new GridLayout(1, 3, 8, 0));
        topPanel.add(typePanel, BorderLayout.SOUTH);

        expenseButton = new JToggleButton("Expense");
        incomeButton = new JToggleButton("Income");
        investmentButton = new JToggleButton("Investment");

        expenseButton.setSelected(true);

        ButtonGroup typeGroup = new ButtonGroup();
        typeGroup.add(expenseButton);
        typeGroup.add(incomeButton);
        typeGroup.add(investmentButton);

        typePanel.add(expenseButton);
        typePanel.add(incomeButton);
        typePanel.add(investmentButton);

        // Form section.
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridLayout(3, 1, 0, 16));
        mainPanel.add(formPanel, BorderLayout.CENTER);

        // Description.
        JPanel descriptionPanel = new JPanel();
        descriptionPanel.setLayout(new BorderLayout(0, 6));

        JLabel descriptionLabel = new JLabel("Description *");
        descriptionPanel.add(descriptionLabel, BorderLayout.NORTH);

        descriptionField = new JTextField();
        descriptionPanel.add(descriptionField, BorderLayout.CENTER);

        formPanel.add(descriptionPanel);

        // Amount and date share the same row.
        JPanel amountDatePanel = new JPanel();
        amountDatePanel.setLayout(new GridLayout(1, 2, 16, 0));
        formPanel.add(amountDatePanel);

        JPanel amountPanel = new JPanel();
        amountPanel.setLayout(new BorderLayout(0, 6));

        JLabel amountLabel = new JLabel("Amount *");
        amountPanel.add(amountLabel, BorderLayout.NORTH);

        amountField = new JTextField();
        amountPanel.add(amountField, BorderLayout.CENTER);

        amountDatePanel.add(amountPanel);

        JPanel datePanel = new JPanel();
        datePanel.setLayout(new BorderLayout(0, 6));

        JLabel dateLabel = new JLabel("Date *");
        datePanel.add(dateLabel, BorderLayout.NORTH);

        dateSpinner = new JSpinner(new SpinnerDateModel());

        JSpinner.DateEditor dateEditor =
            new JSpinner.DateEditor(dateSpinner, "dd/MM/yyyy");

        dateSpinner.setEditor(dateEditor);
        datePanel.add(dateSpinner, BorderLayout.CENTER);

        amountDatePanel.add(datePanel);

        // Category.
        JPanel categoryPanel = new JPanel();
        categoryPanel.setLayout(new BorderLayout(0, 6));

        JLabel categoryLabel = new JLabel("Category");
        categoryPanel.add(categoryLabel, BorderLayout.NORTH);

        categoryComboBox = new JComboBox<String>();
        categoryComboBox.addItem("Select category");

        categoryPanel.add(categoryComboBox, BorderLayout.CENTER);
        formPanel.add(categoryPanel);

        // Bottom buttons.
        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setLayout(new GridLayout(1, 2, 12, 0));
        mainPanel.add(buttonsPanel, BorderLayout.SOUTH);

        JButton cancelButton = new JButton("Cancel");
        buttonsPanel.add(cancelButton);

        saveButton = new JButton("Save transaction");
        buttonsPanel.add(saveButton);

        // Close the dialog when X is clicked.
        closeButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });

        // Close the dialog when Cancel is clicked.
        cancelButton.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }
}