package service;

import model.Transaction;
import model.TransactionType;

public class CostOfLivingSummary {

    private String[] categories;
    private double[] amounts;
    private int categoryCount;
    private double totalExpenses;

    public CostOfLivingSummary(Transaction[] transactions) {
        categories = new String[transactions.length];
        amounts = new double[transactions.length];
        categoryCount = 0;
        totalExpenses = 0;

        for (int i = 0; i < transactions.length; i++) {
            Transaction t = transactions[i];
            if (t != null && t.getType() == TransactionType.EXPENSE) {
                addExpense(t);
            }
        }

        orderByHighestAmount();
    }

    private void addExpense(Transaction t) {
        String category = t.getCategory();
        if (category == null || category.trim().isEmpty()) {
            category = "Other";
        } else {
            category = category.trim();
        }

        int pos = findCategory(category);
        if (pos == -1) {
            pos = categoryCount;
            categories[pos] = category;
            amounts[pos] = 0;
            categoryCount++;
        }

        amounts[pos] = amounts[pos] + t.getAmount();
        totalExpenses = totalExpenses + t.getAmount();
    }

    private int findCategory(String category) {
        for (int i = 0; i < categoryCount; i++) {
            if (categories[i].equals(category)) {
                return i;
            }
        }
        return -1;
    }

    private void orderByHighestAmount() {
        for (int i = 0; i < categoryCount - 1; i++) {
            for (int j = i + 1; j < categoryCount; j++) {
                if (amounts[j] > amounts[i]) {
                    double auxValor = amounts[i];
                    amounts[i] = amounts[j];
                    amounts[j] = auxValor;

                    String auxCategoria = categories[i];
                    categories[i] = categories[j];
                    categories[j] = auxCategoria;
                }
            }
        }
    }

    public double getTotalExpenses() {
        return totalExpenses;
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

    public String getLargestCategory() {
        if (categoryCount == 0 || totalExpenses <= 0) {
            return "...";
        }
        return categories[0];
    }
}