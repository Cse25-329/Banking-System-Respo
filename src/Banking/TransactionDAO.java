
package banking;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class TransactionDAO {

    // Save a transaction
    public boolean saveTransaction(int accountId, Transaction transaction) {

        String sql = """
            INSERT INTO transactions (
                transaction_id,
                account_id,
                transaction_type,
                amount,
                transaction_date
            )
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection connection = DatabaseConnection.connect()) {

            if (connection == null) {
                return false;
            }

            try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

                statement.setString(1, transaction.getTransactionId());
                statement.setInt(2, accountId);
                statement.setString(3, transaction.getTransactionType());
                statement.setDouble(4, transaction.getAmount());

                // Store date as milliseconds
                statement.setString(
                    5,
                    String.valueOf(
                        transaction.getTransactionDate().getTime()
                    )
                );

                statement.executeUpdate();

                System.out.println("Transaction saved successfully.");
                return true;
            }

        } catch (SQLException e) {
            System.out.println(
                "Transaction saving failed: " + e.getMessage()
            );
            return false;
        }
    }

    // Retrieve transaction history
    public List<Transaction> getTransactions(int accountId) {

        List<Transaction> transactions = new ArrayList<>();

        String sql = """
            SELECT transaction_id,
                   transaction_type,
                   amount,
                   transaction_date
            FROM transactions
            WHERE account_id = ?
            ORDER BY transaction_date DESC
            """;

        try (Connection connection = DatabaseConnection.connect()) {

            if (connection == null) {
                return transactions;
            }

            try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

                statement.setInt(1, accountId);

                try (ResultSet result = statement.executeQuery()) {

                    while (result.next()) {

                        String storedDate =
                            result.getString("transaction_date");

                        long milliseconds =
                            Long.parseLong(storedDate);

                        Date transactionDate =
                            new Date(milliseconds);

                        Transaction transaction = new Transaction(
                            result.getString("transaction_id"),
                            result.getString("transaction_type"),
                            result.getDouble("amount"),
                            transactionDate
                        );

                        transactions.add(transaction);
                    }
                }
            }

        } catch (SQLException | NumberFormatException e) {
            System.out.println(
                "Transaction retrieval failed: " + e.getMessage()
            );
        }

        return transactions;
    }

    // Display transaction history in console
    public void viewTransactions(int accountId) {

        List<Transaction> transactions = getTransactions(accountId);

        if (transactions.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }

        for (Transaction transaction : transactions) {
            System.out.println("----------------------");
            System.out.println(transaction.getTransactionDetails());
        }
    }
}
