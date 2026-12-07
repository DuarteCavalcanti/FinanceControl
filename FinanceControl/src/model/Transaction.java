package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Transaction {

    private String description;
    private BigDecimal amount;
    private LocalDate date;
    private String category;
    private TransactionType type;

    public Transaction(String description, BigDecimal amount,
            LocalDate date, String category, TransactionType type) {

        this.description = description;
        this.amount = amount;
        this.date = date;
        this.category = category;
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getCategory() {
        return category;
    }

    public TransactionType getType() {
        return type;
    }
}