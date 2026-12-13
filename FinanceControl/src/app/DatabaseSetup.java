package app;

import java.sql.Connection;
import java.sql.SQLException;
import repository.Database;

public class DatabaseSetup {

    public static void main(String[] args) {
        try (Connection connection = Database.connect()) {
            System.out.println("Database is ready.");
            System.out.println("File: " + Database.getPath());
        } catch (SQLException e) {
            System.out.println("Unable to open the database.");
            System.out.println(e.getMessage());
        }
    }
}

