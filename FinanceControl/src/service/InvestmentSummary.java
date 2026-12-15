package service;

import model.Transaction;
import model.TransactionType;

public class InvestmentSummary {
    private final String[] categories;
    private final double[] amounts;
    private int categoryCount;
    private int investmentCount;
    private double total;

    public InvestmentSummary(Transaction[] transactions) {
        // Mesmo se cada aporte tiver um tipo diferente, os vetores terão espaço.
        categories = new String[transactions.length];
        amounts = new double[transactions.length];

        for (Transaction transaction : transactions) {
            if (transaction != null && transaction.getType() == TransactionType.INVESTMENT) {
                addInvestment(transaction);
            }
        }
    }

    private void addInvestment(Transaction transaction) {
        String category = transaction.getCategory();
        if (category == null || category.isBlank()) {
            category = "Other";
        }

        // A categoria e o valor acumulado ficam na mesma posição dos dois vetores.
        int index = findCategory(category);
        if (index == -1) {
            index = categoryCount;
            categories[index] = category;
            categoryCount++;
        }

        amounts[index] += transaction.getAmount();
        total += transaction.getAmount();
        investmentCount++;
    }

    private int findCategory(String category) {
        for (int i = 0; i < categoryCount; i++) {
            if (categories[i].equals(category)) {
                return i;
            }
        }
        return -1;
    }

    public double getTotal() {
        return total;
    }

    public int getInvestmentCount() {
        return investmentCount;
    }

    public int getCategoryCount() {
        return categoryCount;
    }

    public String getCategory(int index) {
        return categories[index];
    }

    public double getAmount(int index) {
        return amounts[index];
    }
}
