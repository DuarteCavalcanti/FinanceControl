package repository;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class AuthenticationSchema {
    private static final String CREATE_USERS = "CREATE TABLE IF NOT EXISTS users (id INTEGER PRIMARY KEY AUTOINCREMENT, email TEXT UNIQUE COLLATE NOCASE, password_hash TEXT NOT NULL, CHECK (email IS NULL OR length(trim(email)) >= 3))";
    private static final String CREATE_REPLACEMENT = "CREATE TABLE financecontrol_users_email_new (id INTEGER PRIMARY KEY AUTOINCREMENT, email TEXT UNIQUE COLLATE NOCASE, password_hash TEXT NOT NULL, CHECK (email IS NULL OR length(trim(email)) >= 3))";
    private static final String COPY_EMAIL = "INSERT INTO financecontrol_users_email_new (id, email, password_hash) SELECT id, lower(trim(email)), password_hash FROM users";
    private static final String COPY_IDS = "INSERT INTO financecontrol_users_email_new (id, email, password_hash) SELECT id, NULL, password_hash FROM users";
    private static final String DROP_PREVIOUS = "DROP TABLE users";
    private static final String RENAME_REPLACEMENT = "ALTER TABLE financecontrol_users_email_new RENAME TO users";
    private static final String NORMALIZE_EMAIL = "UPDATE users SET email = lower(trim(email)) WHERE email IS NOT NULL AND email <> lower(trim(email))";
    private static final String EMAIL_INDEX = "CREATE UNIQUE INDEX IF NOT EXISTS financecontrol_users_email ON users (email COLLATE NOCASE)";

    private AuthenticationSchema() {
    }

    public static Connection connect() throws SQLException {
        Connection connection = Database.connect();
        try {
            prepare(connection);
            return connection;
        } catch (SQLException exception) {
            try {
                connection.close();
            } catch (SQLException closeException) {
                exception.addSuppressed(closeException);
            }
            throw exception;
        }
    }

    private static void prepare(Connection connection) throws SQLException {
        boolean foreignKeys;
        try (Statement statement = connection.createStatement();
                ResultSet setting = statement.executeQuery("PRAGMA foreign_keys")) {
            foreignKeys = setting.next() && setting.getInt(1) == 1;
        }
        // O SQLite exige alterar esta opção antes de iniciar a transação que recria a tabela.
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = OFF");
        }
        connection.setAutoCommit(false);
        try {
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate(CREATE_USERS);
                boolean hasUsername = false;
                boolean hasEmail = false;
                try (ResultSet columns = statement.executeQuery("PRAGMA table_info(users)")) {
                    while (columns.next()) {
                        String name = columns.getString("name");
                        if ("username".equalsIgnoreCase(name)) {
                            hasUsername = true;
                        } else if ("email".equalsIgnoreCase(name)) {
                            hasEmail = true;
                        }
                    }
                }
                if (hasUsername) {
                    statement.executeUpdate(CREATE_REPLACEMENT);
                    if (hasEmail) {
                        statement.executeUpdate(COPY_EMAIL);
                    } else {
                        statement.executeUpdate(COPY_IDS);
                    }
                    statement.executeUpdate(DROP_PREVIOUS);
                    statement.executeUpdate(RENAME_REPLACEMENT);
                }
                statement.executeUpdate(NORMALIZE_EMAIL);
                statement.executeUpdate(EMAIL_INDEX);
                try (ResultSet violations = statement.executeQuery("PRAGMA foreign_key_check")) {
                    if (violations.next()) {
                        throw new SQLException("The account update would leave invalid references.");
                    }
                }
            }
            connection.commit();
        } catch (SQLException exception) {
            connection.rollback();
            throw exception;
        } finally {
            connection.setAutoCommit(true);
            try (Statement statement = connection.createStatement()) {
                if (foreignKeys) {
                    statement.execute("PRAGMA foreign_keys = ON");
                } else {
                    statement.execute("PRAGMA foreign_keys = OFF");
                }
            }
        }
    }
}
