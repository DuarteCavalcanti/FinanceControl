package repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import model.Transaction;

public class TransactionRepository {

    private int userId;

    public TransactionRepository() {
        this(0);
    }

    public TransactionRepository(int userId) {
        if (userId < 0) {
            throw new IllegalArgumentException("Invalid user.");
        }
        this.userId = userId;
    }

    public void add(Transaction transaction) {
        if (transaction == null) {
            throw new IllegalArgumentException("Transaction is required.");
        }

        String sql = "INSERT INTO transactions "
            + "(user_id, description, amount, date, category, type) "
            + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = Database.connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            if (userId == 0) {
                statement.setNull(1, Types.INTEGER);
            } else {
                statement.setInt(1, userId);
            }

            statement.setString(2, transaction.getDescription());
            statement.setDouble(3, transaction.getAmount());
            statement.setString(4, transaction.getDate());
            statement.setString(5, transaction.getCategory());
            statement.setInt(6, transaction.getType());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to save the transaction in the database.", e);
        }
    }

    public Transaction[] getAll() {
        String sql = "SELECT description, amount, date, category, type "
            + "FROM transactions ";

        if (userId == 0) {
            sql = sql + "WHERE user_id IS NULL ";
        } else {
            sql = sql + "WHERE user_id = ? ";
        }

        sql = sql + "ORDER BY id";

        try (Connection connection = Database.connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            if (userId > 0) {
                statement.setInt(1, userId);
            }

            try (ResultSet result = statement.executeQuery()) {
                Transaction[] transactions = new Transaction[10];
                int transactionCount = 0;

                while (result.next()) {
                    if (transactionCount == transactions.length) {
                        Transaction[] newTransactions =
                            new Transaction[transactions.length + 10];

                        for (int i = 0; i < transactions.length; i++) {
                            newTransactions[i] = transactions[i];
                        }

                        transactions = newTransactions;
                    }

                    transactions[transactionCount] = new Transaction(
                        result.getString("description"),
                        result.getDouble("amount"),
                        result.getString("date"),
                        result.getString("category"),
                        result.getInt("type")
                    );
                    transactionCount++;
                }

                Transaction[] copy = new Transaction[transactionCount];

                for (int i = 0; i < transactionCount; i++) {
                    copy[i] = transactions[i];
                }

                return copy;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to load transactions from the database.", e);
        }
    }
}

