package screens_components;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SpinnerDateModel;

import model.Transaction;
import model.TransactionType;
import repository.TransactionRepository;
import service.TransactionService;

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

    private TransactionRepository transactionRepository;

    public NewTransactionDialog() {
        setTitle("Add transaction");
        setSize(480, 460);
        setModal(true);
        setResizable(false);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(0, 20));

        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        setContentPane(mainPanel);

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BorderLayout(0, 16));
        mainPanel.add(topPanel, BorderLayout.NORTH);

        JPanel headingPanel = new JPanel();
        headingPanel.setLayout(new BorderLayout(0, 6));
        topPanel.add(headingPanel, BorderLayout.NORTH);

        JLabel titleLabel = new JLabel("Add transaction");
        headingPanel.add(titleLabel, BorderLayout.CENTER);

        JLabel subtitleLabel = new JLabel(
            "Organize your transactions in a few steps."
        );
        headingPanel.add(subtitleLabel, BorderLayout.SOUTH);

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

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridLayout(3, 1, 0, 16));
        mainPanel.add(formPanel, BorderLayout.CENTER);

        JPanel descriptionPanel = new JPanel();
        descriptionPanel.setLayout(new BorderLayout(0, 6));

        JLabel descriptionLabel = new JLabel("Description *");
        descriptionPanel.add(descriptionLabel, BorderLayout.NORTH);

        descriptionField = new JTextField();
        descriptionPanel.add(descriptionField, BorderLayout.CENTER);

        formPanel.add(descriptionPanel);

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
        dateEditor.getFormat().setLenient(false);

        dateEditor.getTextField().setFocusLostBehavior(
            JFormattedTextField.PERSIST
        );

        datePanel.add(dateSpinner, BorderLayout.CENTER);
        amountDatePanel.add(datePanel);

        JPanel categoryPanel = new JPanel();
        categoryPanel.setLayout(new BorderLayout(0, 6));

        JLabel categoryLabel = new JLabel("Category");
        categoryPanel.add(categoryLabel, BorderLayout.NORTH);

        categoryComboBox = new JComboBox<String>();
        categoryComboBox.addItem("Select category");

        categoryPanel.add(categoryComboBox, BorderLayout.CENTER);
        formPanel.add(categoryPanel);

        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setLayout(new GridLayout(1, 2, 12, 0));
        mainPanel.add(buttonsPanel, BorderLayout.SOUTH);

        JButton cancelButton = new JButton("Cancel");
        buttonsPanel.add(cancelButton);

        saveButton = new JButton("Save transaction");
        buttonsPanel.add(saveButton);

        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                validateForm();
            }
        });

        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }

    public void setTransactionRepository(
            TransactionRepository transactionRepository) {

        this.transactionRepository = transactionRepository;
    }

    private void validateForm() {

        String description = descriptionField.getText().trim();
        String amountText = amountField.getText().trim();

        BigDecimal amount = null;

        if (!amountText.isEmpty()) {
            try {
                amount = parseAmount(amountText);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(
                    this,
                    "Enter a valid amount, such as 25.000,50."
                );
                return;
            }
        }

        try {
            dateSpinner.commitEdit();
        } catch (ParseException e) {
            JOptionPane.showMessageDialog(
                this,
                "Enter a valid date."
            );
            return;
        }

        Date selectedDate = (Date) dateSpinner.getValue();

        LocalDate date = selectedDate.toInstant()
            .atZone(ZoneId.systemDefault())
            .toLocalDate();

        TransactionType type = null;

        if (expenseButton.isSelected()) {
            type = TransactionType.EXPENSE;
        } else if (incomeButton.isSelected()) {
            type = TransactionType.INCOME;
        } else if (investmentButton.isSelected()) {
            type = TransactionType.INVESTMENT;
        }

        String category =
            (String) categoryComboBox.getSelectedItem();

        if (categoryComboBox.getSelectedIndex() <= 0) {
            category = null;
        }

        Transaction transaction = new Transaction(
            description,
            amount,
            date,
            category,
            type
        );

        TransactionService transactionService =
            new TransactionService();

        String errorMessage =
            transactionService.validateTransaction(transaction);

        if (!errorMessage.isEmpty()) {
            JOptionPane.showMessageDialog(this, errorMessage);
            return;
        }

        if (transactionRepository == null) {
            JOptionPane.showMessageDialog(
                this,
                "Unable to save. Close and reopen the transaction form."
            );
            return;
        }

        transactionRepository.add(transaction);

        JOptionPane.showMessageDialog(
            this,
            "Transaction saved successfully."
        );

        dispose();
    }

    private BigDecimal parseAmount(String amountText) {

        if (amountText.matches(
                "[+-]?\\d{1,3}(\\.\\d{3})+(,\\d{1,2})?")) {

            amountText = amountText.replace(".", "");
            amountText = amountText.replace(",", ".");

        } else if (amountText.matches(
                "[+-]?\\d+([,.]\\d{1,2})?")) {

            amountText = amountText.replace(",", ".");

        } else {
            throw new NumberFormatException();
        }

        return new BigDecimal(amountText);
    }
}