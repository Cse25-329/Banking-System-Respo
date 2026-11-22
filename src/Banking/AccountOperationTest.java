
package banking;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

public class AccountOperationTest {

    public static void main(String[] args) {

        String username = "peter123";
        int customerId = new CustomerDAO().getCustomerId(username);

        if (customerId == -1) {
            System.out.println("Customer not found.");
            return;
        }

        // 1. Restore the savings account balance
        String restoreSql = """
            UPDATE accounts
            SET balance = 1000
            WHERE account_number = 'DBSA001'
            AND account_type = 'SavingsAccount'
            AND customer_id = ?
            """;

        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement =
                     connection.prepareStatement(restoreSql)) {

            statement.setInt(1, customerId);

            int updated = statement.executeUpdate();

            if (updated != 1) {
                System.out.println("Savings account restoration failed.");
                return;
            }

            System.out.println("Savings balance restored to BWP 1000.");

        } catch (Exception e) {
            System.out.println("Restoration error: " + e.getMessage());
            return;
        }

        // 2. Find or create a cheque account
        String accountNumber = "DBCA001";
        double balance = 2000;
        boolean accountExists = false;

        String findSql = """
            SELECT balance, account_type
            FROM accounts
            WHERE account_number = ?
            AND customer_id = ?
            """;

        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement =
                     connection.prepareStatement(findSql)) {

            statement.setString(1, accountNumber);
            statement.setInt(2, customerId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    if (!"ChequeAccount".equals(
                            result.getString("account_type"))) {

                        System.out.println(
                            "Account number belongs to another account type."
                        );
                        return;
                    }

                    balance = result.getDouble("balance");
                    accountExists = true;
                }
            }

        } catch (Exception e) {
            System.out.println("Cheque account lookup failed: " +
                e.getMessage());
            return;
        }

        Customer customer = new Customer(
            "Peter", "Jones", "Male", username, "password123"
        );

        ChequeAccount cheque = new ChequeAccount(
            "Gaborone",
            accountNumber,
            balance,
            true,
            "ABC Company",
            "Gaborone"
        );

        AccountController controller =
            new AccountController(customer, customerId);

        if (!accountExists) {
            controller.openAccount(cheque);
            System.out.println("Cheque account created.");
        }

        // 3. Test deposit and withdrawal
        System.out.println("\n===== CHEQUE ACCOUNT TEST =====");

        System.out.println("Opening balance: BWP " +
            controller.viewBalance(cheque));

        controller.deposit(cheque, 200);

        System.out.println("After deposit: BWP " +
            controller.viewBalance(cheque));

        controller.withdraw(cheque, 100);

        System.out.println("After withdrawal: BWP " +
            controller.viewBalance(cheque));

        // 4. Compare in-memory and database transaction IDs
        System.out.println("\n===== TRANSACTION ID CONSISTENCY TEST =====");

        List<Transaction> memoryTransactions =
            cheque.viewTransactions();

        List<Transaction> databaseTransactions =
            controller.viewTransactions(cheque);

        boolean allMatched = true;

        for (Transaction memoryTransaction : memoryTransactions) {

            boolean found = false;

            for (Transaction databaseTransaction : databaseTransactions) {

                if (memoryTransaction.getTransactionId().equals(
                        databaseTransaction.getTransactionId())) {

                    found = true;
                    break;
                }
            }

            System.out.println(
                "Transaction ID: " +
                memoryTransaction.getTransactionId()
            );

            System.out.println(
                found ? "MATCHED in database."
                      : "NOT FOUND in database."
            );

            if (!found) {
                allMatched = false;
            }
        }

        if (allMatched && !memoryTransactions.isEmpty()) {
            System.out.println(
                "\nSUCCESS: All in-memory transaction IDs match the database."
            );
        } else {
            System.out.println(
                "\nFAILED: Transaction ID consistency needs investigation."
            );
        }

        // 5. Display database accounts
        System.out.println("\n===== DATABASE ACCOUNTS =====");

        new AccountDAO().viewCustomerAccounts(customerId);

        System.out.println("\nOperation test completed.");
    }
}
