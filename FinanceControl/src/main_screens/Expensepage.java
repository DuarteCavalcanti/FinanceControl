package main_screens;

public class Expensepage {
    private final String category;
    private final double amount;

    public Expensepage(String category, double amount) {
        this.category = category;
        this.amount = amount;
    }

    public String getCategory() { return category; }
    public double getAmount() { return amount; }
}
