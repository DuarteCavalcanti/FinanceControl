package repository;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {

    public static String getPath() {
        File folder = new File(System.getProperty("user.home"), "FinanceControl");
        File file = new File(folder, "finance.db");
        return file.getAbsolutePath();
    }

    public static Connection connect() throws SQLException {
        File file = new File(getPath());
        File folder = file.getParentFile();

        if (!folder.exists() && !folder.mkdirs()) {
            throw new SQLException("Unable to create the database folder.");
        }

        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException("SQLite driver not found. Add the JAR in lib to Build Path.", e);
        }

        Connection connection = DriverManager.getConnection("jdbc:sqlite:" + getPath());

        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
            statement.execute("PRAGMA busy_timeout = 5000");

            statement.execute(
                "CREATE TABLE IF NOT EXISTS users ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "username TEXT NOT NULL UNIQUE COLLATE NOCASE, "
                + "password_hash TEXT NOT NULL, "
                + "CHECK (length(trim(username)) >= 3))"
            );

            statement.execute(
                "CREATE TABLE IF NOT EXISTS transactions ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "user_id INTEGER, "
                + "description TEXT NOT NULL, "
                + "amount REAL NOT NULL CHECK (amount > 0), "
                + "date TEXT NOT NULL, "
                + "category TEXT, "
                + "type INTEGER NOT NULL CHECK (type IN (1, 2, 3)), "
                + "FOREIGN KEY (user_id) REFERENCES users(id), "
                + "CHECK (length(trim(description)) > 0), "
                + "CHECK (length(trim(date)) > 0))"
            );

            statement.execute(
                "CREATE INDEX IF NOT EXISTS transactions_user_index "
                + "ON transactions(user_id)"
            );
        } catch (SQLException e) {
            connection.close();
            throw e;
        }

        return connection;
    }
}

