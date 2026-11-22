package banking;

import java.sql.Connection;

public class DatabaseTest {

    public static void main(String[] args) {

        Connection connection = DatabaseConnection.connect();

        if (connection != null) {
            System.out.println("SQLite test passed!");

            try {
                connection.close();
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }

        } else {
            System.out.println("SQLite test failed.");
        }
    }
}