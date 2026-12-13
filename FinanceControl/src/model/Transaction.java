package model;

public class Transaction {

    private String description;
    private double amount;
    private String date;
    private String category;
    private int type;

    public Transaction(String description, double amount, String date,
            String category, int type) {
        this.description = description;
        this.amount = amount;
        this.date = date;
        this.category = category;
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public double getAmount() {
        return amount;
    }

    public String getDate() {
        return date;
    }

    public String getCategory() {
        return category;
    }

    public int getType() {
        return type;
    }
}
