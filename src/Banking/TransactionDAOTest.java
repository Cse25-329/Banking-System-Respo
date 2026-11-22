package banking;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class TransactionDAOTest {

    public static void main(String[] args) {

        int accountId = -1;

        String sql = """
            SELECT account_id
            FROM accounts
            WHERE account_number = ?
            """;

        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, "DBSA001");

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    accountId = result.getInt("account_id");
                }
            }

        } catch (Exception e) {
            System.out.println(
                "Account lookup failed: " + e.getMessage()
            );
            return;
        }

        if (accountId == -1) {
            System.out.println("Account not found.");
            return;
        }

        System.out.println("Account ID: " + accountId);

        Transaction transaction = new Transaction("DEPOSIT", 500);

        TransactionDAO transactionDAO = new TransactionDAO();

        boolean saved = transactionDAO.saveTransaction(
            accountId, transaction
        );

        System.out.println("Transaction saved: " + saved);

        System.out.println("\n===== TRANSACTION HISTORY =====");

        transactionDAO.viewTransactions(accountId);

        System.out.println("\nTransaction test completed.");
    }
}