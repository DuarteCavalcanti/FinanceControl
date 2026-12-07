package service;

import java.math.BigDecimal;
import java.util.ArrayList;

import model.Transaction;
import model.TransactionType;

public class TransactionService {

    public String validateTransaction(Transaction transaction) {

        if (transaction == null) {
            return "Transaction is required.";
        }

        if (transaction.getDescription() == null
                || transaction.getDescription().trim().isEmpty()) {
            return "Enter a description.";
        }

        if (transaction.getAmount() == null) {
            return "Enter an amount.";
        }

        if (transaction.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return "The amount must be greater than zero.";
        }

        if (transaction.getDate() == null) {
            return "Select a date.";
        }

        if (transaction.getType() == null) {
            return "Select a transaction type.";
        }

        return "";
    }

    public BigDecimal calculateTotal(
            ArrayList<Transaction> transactions,
            TransactionType type) {

        BigDecimal total = BigDecimal.ZERO;

        for (Transaction transaction : transactions) {

            if (transaction.getType() == type) {
                total = total.add(transaction.getAmount());
            }
        }

        return total;
    }

    public BigDecimal calculateBalance(
            ArrayList<Transaction> transactions) {

        BigDecimal income = calculateTotal(
            transactions,
            TransactionType.INCOME
        );

        BigDecimal expenses = calculateTotal(
            transactions,
            TransactionType.EXPENSE
        );

        BigDecimal investments = calculateTotal(
            transactions,
            TransactionType.INVESTMENT
        );

        return income.subtract(expenses).subtract(investments);
    }
}