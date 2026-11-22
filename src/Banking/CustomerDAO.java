
package banking;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CustomerDAO {

    // Register a new customer
    public boolean registerCustomer(Customer customer, String password) {

        String sql = """
            INSERT INTO customers
            (firstname, surname, gender, username, password)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection connection = DatabaseConnection.connect()) {

            if (connection == null) {
                return false;
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                statement.setString(1, customer.getFirstname());
                statement.setString(2, customer.getSurname());
                statement.setString(3, customer.getGender());
                statement.setString(4, customer.getUsername());
                statement.setString(5, password);

                statement.executeUpdate();

                System.out.println("Customer registered in database.");
                return true;
            }

        } catch (SQLException e) {
            System.out.println(
                "Registration failed: " + e.getMessage()
            );
            return false;
        }
    }

    // Authenticate customer
    public boolean loginCustomer(String username, String password) {

        String sql = """
            SELECT customer_id
            FROM customers
            WHERE username = ? AND password = ?
            """;

        try (Connection connection = DatabaseConnection.connect()) {

            if (connection == null) {
                return false;
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                statement.setString(1, username);
                statement.setString(2, password);

                try (ResultSet result = statement.executeQuery()) {
                    return result.next();
                }
            }

        } catch (SQLException e) {
            System.out.println("Login failed: " + e.getMessage());
            return false;
        }
    }

    // Retrieve customer ID
    public int getCustomerId(String username) {

        String sql = """
            SELECT customer_id
            FROM customers
            WHERE username = ?
            """;

        try (Connection connection = DatabaseConnection.connect()) {

            if (connection == null) {
                return -1;
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                statement.setString(1, username);

                try (ResultSet result = statement.executeQuery()) {

                    if (result.next()) {
                        return result.getInt("customer_id");
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println(
                "Customer lookup failed: " + e.getMessage()
            );
        }

        return -1;
    }

    // Retrieve complete customer details
    public Customer getCustomer(String username) {

        String sql = """
            SELECT firstname, surname, gender, username, password
            FROM customers
            WHERE username = ?
            """;

        try (Connection connection = DatabaseConnection.connect()) {

            if (connection == null) {
                return null;
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                statement.setString(1, username);

                try (ResultSet result = statement.executeQuery()) {

                    if (result.next()) {

                        return new Customer(
                            result.getString("firstname"),
                            result.getString("surname"),
                            result.getString("gender"),
                            result.getString("username"),
                            result.getString("password")
                        );
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println(
                "Customer retrieval failed: " + e.getMessage()
            );
        }

        return null;
    }
}
