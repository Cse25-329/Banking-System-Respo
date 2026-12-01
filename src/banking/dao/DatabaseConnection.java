package banking;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {

    private static final String URL = "jdbc:sqlite:banking.db";

    public static Connection connect() {

        try {
            Connection connection = DriverManager.getConnection(URL);

            try (Statement statement = connection.createStatement()) {
                statement.execute("PRAGMA foreign_keys = ON");
            }

            System.out.println("Database connected successfully.");

            return connection;

        } catch (SQLException e) {

            System.out.println("Database connection failed: "
                    + e.getMessage());

            throw new RuntimeException(
                "Unable to connect to the banking database.", e
            );
        }
    }
}