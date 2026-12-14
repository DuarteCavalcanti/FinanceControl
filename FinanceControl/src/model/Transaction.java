package model;

public class Transaction {

    private final long id;
    private String description;
    private double amount;
    private String date;
    private String category;
    private int type;

    public Transaction(String description, double amount, String date,
            String category, int type) {
        this(0, description, amount, date, category, type);
    }

    public Transaction(long id, String description, double amount, String date,
            String category, int type) {
        this.id = id;
        this.description = description;
        this.amount = amount;
        this.date = date;
        this.category = category;
        this.type = type;
    }

    public long getId() {
        return id;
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
