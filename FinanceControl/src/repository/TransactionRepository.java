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
            + "(description, amount, date, category, type, user_id) "
            + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = Database.connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            bindTransaction(statement, transaction);
            bindUser(statement, 6);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to save the transaction in the database.", e);
        }
    }

    // O usuário 0 representa lançamentos sem conta. No banco, eles usam NULL.
    private void bindUser(PreparedStatement statement, int index) throws SQLException {
        if (userId == 0) {
            statement.setNull(index, Types.INTEGER);
        } else {
            statement.setInt(index, userId);
        }
    }

    private void bindTransaction(PreparedStatement statement, Transaction transaction) throws SQLException {
        statement.setString(1, transaction.getDescription());
        statement.setDouble(2, transaction.getAmount());
        statement.setString(3, transaction.getDate());
        statement.setString(4, transaction.getCategory());
        statement.setInt(5, transaction.getType());
    }

    // Conferimos o usuário e o identificador tanto na edição quanto na exclusão.
    public void update(Transaction transaction) {
        String sql = "UPDATE transactions SET description = ?, amount = ?, date = ?, "
            + "category = ?, type = ? WHERE user_id IS ? AND id = ?";
        try (Connection connection = Database.connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            bindTransaction(statement, transaction);
            bindUser(statement, 6);
            statement.setLong(7, transaction.getId());
            if (statement.executeUpdate() != 1) {
                throw new IllegalStateException("Transaction no longer available.");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to update the transaction.", e);
        }
    }

    public void delete(long id) {
        String sql = "DELETE FROM transactions WHERE id = ? AND user_id IS ?";
        try (Connection connection = Database.connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            bindUser(statement, 2);
            if (statement.executeUpdate() != 1) {
                throw new IllegalStateException("Transaction no longer available.");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to delete the transaction.", e);
        }
    }

    public Transaction[] getAll() {
        String sql = "SELECT id, description, amount, date, category, type "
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
                        result.getLong("id"),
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

