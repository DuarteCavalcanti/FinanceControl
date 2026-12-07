package repository;

import java.util.ArrayList;

import model.Transaction;

public class TransactionRepository {

    private ArrayList<Transaction> transactions;

    public TransactionRepository() {
        transactions = new ArrayList<Transaction>();
    }

    public void add(Transaction transaction) {
        transactions.add(transaction);
    }

    public ArrayList<Transaction> getAll() {
        return new ArrayList<Transaction>(transactions);
    }
}