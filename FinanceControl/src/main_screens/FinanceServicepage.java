package main_screens;

import java.util.Arrays;
import java.util.List;

// Classe responsável pelos dados e cálculos financeiros do painel.
public class FinanceServicepage {
    private final double monthlyIncome = 8500.00;

    // Dados de exemplo para reproduzir o painel do print.
    public List<Expensepage> getExpenses() {
        return Arrays.asList(
            new Expensepage("House", 2520.00),
            new Expensepage("Food", 840.00),
            new Expensepage("Transport", 420.00),
            new Expensepage("Health", 420.00)
        );
    }

    public double getTotalExpenses() {
        return getExpenses().stream().mapToDouble(Expensepage::getAmount).sum();
    }

    public double getIncomeShare() {
        if (monthlyIncome == 0) return 0;
        return (getTotalExpenses() / monthlyIncome) * 100;
    }

    public String getLargestCategory() {
        return getExpenses().stream()
            .max((a, b) -> Double.compare(a.getAmount(), b.getAmount()))
            .map(Expensepage::getCategory)
            .orElse("- ");
    }

    public double getMonthlyIncome() {
        return monthlyIncome;
    }
}
