package banking;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class ForeignKeyTest {

    public static void main(String[] args) {

        try (Connection connection = DatabaseConnection.connect();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(
                 "PRAGMA foreign_keys"
             )) {

            if (result.next()) {
                int enabled = result.getInt(1);

                System.out.println("Foreign keys enabled: " + enabled);

                if (enabled == 1) {
                    System.out.println("SUCCESS: Foreign-key enforcement is ON.");
                } else {
                    System.out.println("FAILED: Foreign-key enforcement is OFF.");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}