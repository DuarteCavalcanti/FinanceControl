import java.util.Arrays;
import java.util.List;

// Classe responsável pelos dados e cálculos financeiros do painel.
public class FinanceService {
    private final double monthlyIncome = 8500.00;

    // Dados de exemplo para reproduzir o painel do print.
    public List<Expense> getExpenses() {
        return Arrays.asList(
            new Expense("House", 2520.00),
            new Expense("Food", 840.00),
            new Expense("Transport", 420.00),
            new Expense("Health", 420.00)
        );
    }

    public double getTotalExpenses() {
        return getExpenses().stream().mapToDouble(Expense::getAmount).sum();
    }

    public double getIncomeShare() {
        if (monthlyIncome == 0) return 0;
        return (getTotalExpenses() / monthlyIncome) * 100;
    }

    public String getLargestCategory() {
        return getExpenses().stream()
            .max((a, b) -> Double.compare(a.getAmount(), b.getAmount()))
            .map(Expense::getCategory)
            .orElse("- ");
    }

    public double getMonthlyIncome() {
        return monthlyIncome;
    }
}
