package screens_components;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;

import model.Transaction;
import model.TransactionType;

public class TransactionDetailsDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private JLabel descriptionLabel;
    private JLabel amountLabel;
    private JLabel dateValueLabel;
    private JLabel categoryValueLabel;
    private JLabel statusValueLabel;

    public TransactionDetailsDialog() {
        setTitle("Transaction details");
        setSize(480, 420);
        setModal(true);
        setResizable(false);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 20));

        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        setContentPane(mainPanel);

        JPanel headingPanel = new JPanel(
            new GridLayout(3, 1, 0, 8)
        );

        JLabel titleLabel = new JLabel("Transaction details");
        headingPanel.add(titleLabel);

        descriptionLabel = new JLabel("");
        headingPanel.add(descriptionLabel);

        amountLabel = new JLabel("");
        headingPanel.add(amountLabel);

        mainPanel.add(headingPanel, BorderLayout.NORTH);

        JPanel detailsPanel = new JPanel(
            new GridLayout(3, 2, 12, 12)
        );

        JLabel dateLabel = new JLabel("Date");
        detailsPanel.add(dateLabel);

        dateValueLabel = new JLabel("");
        detailsPanel.add(dateValueLabel);

        JLabel categoryLabel = new JLabel("Category");
        detailsPanel.add(categoryLabel);

        categoryValueLabel = new JLabel("");
        detailsPanel.add(categoryValueLabel);

        JLabel statusLabel = new JLabel("Status");
        detailsPanel.add(statusLabel);

        statusValueLabel = new JLabel("Not specified");
        detailsPanel.add(statusValueLabel);

        mainPanel.add(detailsPanel, BorderLayout.CENTER);

        JButton backButton = new JButton("Back to transactions");
        mainPanel.add(backButton, BorderLayout.SOUTH);

        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }

    public void setTransaction(Transaction transaction) {

        descriptionLabel.setText(
            transaction.getDescription()
        );

        NumberFormat currencyFormatter =
            NumberFormat.getCurrencyInstance(
                Locale.forLanguageTag("pt-BR")
            );

        String sign = "- ";

        if (transaction.getType() == TransactionType.INCOME) {
            sign = "+ ";
        }

        amountLabel.setText(
            sign + currencyFormatter.format(transaction.getAmount())
        );

        DateTimeFormatter dateFormatter =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

        dateValueLabel.setText(
            transaction.getDate().format(dateFormatter)
        );

        String category = transaction.getCategory();

        if (category == null || category.trim().isEmpty()) {
            category = "Not specified";
        }

        categoryValueLabel.setText(category);
    }
}