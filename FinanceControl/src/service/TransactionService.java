package service;

import model.Transaction;
import model.TransactionType;

public class TransactionService {

    public String validateTransaction(Transaction transaction) {
        if (transaction == null) {
            return "Transaction is required.";
        }

        if (transaction.getDescription() == null) {
            return "Enter a description.";
        }

        if (transaction.getDescription().trim().length() == 0) {
            return "Enter a description.";
        }

        if (transaction.getAmount() <= 0) {
            return "The amount must be greater than zero.";
        }

        if (transaction.getDate() == null) {
            return "Select a date.";
        }

        if (transaction.getDate().trim().length() == 0) {
            return "Select a date.";
        }

        int type = transaction.getType();

        if (type != TransactionType.EXPENSE
                && type != TransactionType.INCOME
                && type != TransactionType.INVESTMENT) {
            return "Select a transaction type.";
        }

        return "";
    }

    public double calculateTotal(Transaction[] transactions, int type) {
        double total = 0;

        for (int i = 0; i < transactions.length; i++) {
            if (transactions[i] != null) {
                if (transactions[i].getType() == type) {
                    total = total + transactions[i].getAmount();
                }
            }
        }

        return total;
    }

    public double calculateBalance(Transaction[] transactions) {
        double income = calculateTotal(transactions, TransactionType.INCOME);
        double expenses = calculateTotal(transactions, TransactionType.EXPENSE);
        double investments = calculateTotal(transactions, TransactionType.INVESTMENT);

        double balance = income - expenses - investments;

        return balance;
    }

    public Transaction[] filterByMonth(Transaction[] transactions, int month, int year) {
        if (month < 1 || month > 12 || year < 1) {
            throw new IllegalArgumentException("Invalid month or year.");
        }

        String monthText = String.valueOf(month);
        if (month < 10) {
            monthText = "0" + monthText;
        }

        String yearText = String.valueOf(year);
        while (yearText.length() < 4) {
            yearText = "0" + yearText;
        }

        Transaction[] selectedTransactions = new Transaction[transactions.length];
        int transactionCount = 0;

        for (int i = 0; i < transactions.length; i++) {
            Transaction transaction = transactions[i];

            if (transaction != null) {
                String date = transaction.getDate();

                if (date != null && date.length() == 10) {
                    String transactionMonth = date.substring(3, 5);
                    String transactionYear = date.substring(6, 10);

                    if (transactionMonth.equals(monthText)
                            && transactionYear.equals(yearText)) {
                        selectedTransactions[transactionCount] = transaction;
                        transactionCount++;
                    }
                }
            }
        }

        Transaction[] result = new Transaction[transactionCount];

        for (int i = 0; i < transactionCount; i++) {
            result[i] = selectedTransactions[i];
        }

        return result;
    }
}

