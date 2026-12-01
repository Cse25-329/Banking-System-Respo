
package banking;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {

    private void setAccountDetails(
            PreparedStatement statement,
            int customerId,
            Account account) throws SQLException {

        statement.setInt(1, customerId);
        statement.setString(2, account.getBranch());
        statement.setString(3, account.getAccountNumber());
        statement.setString(4, account.getClass().getSimpleName());
        statement.setDouble(5, account.viewBalance());

        if (account instanceof SavingsAccount) {
            statement.setDouble(6, 0.0005);
            statement.setNull(7, Types.VARCHAR);
            statement.setNull(8, Types.VARCHAR);
            statement.setNull(9, Types.REAL);

        } else if (account instanceof InvestementAccount investment) {
            statement.setDouble(6, investment.getInterestRate());
            statement.setNull(7, Types.VARCHAR);
            statement.setNull(8, Types.VARCHAR);
            statement.setDouble(9, investment.getMinimumDeposit());

        } else if (account instanceof ChequeAccount cheque) {
            statement.setDouble(6, 0.0);
            statement.setString(7, cheque.getEmployerName());
            statement.setString(8, cheque.getEmployerAddress());
            statement.setNull(9, Types.REAL);

        } else {
            throw new IllegalArgumentException("Unsupported account type.");
        }
    }

    public boolean saveAccount(int customerId, Account account) {

        String sql = """
            INSERT INTO accounts (
                customer_id, branch, account_number, account_type,
                balance, interest_rate, employer_name,
                employer_address, minimum_deposit
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection connection = DatabaseConnection.connect()) {

            if (connection == null) return false;

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                setAccountDetails(statement, customerId, account);
                statement.executeUpdate();
                return true;
            }

        } catch (SQLException e) {
            System.out.println("Account saving failed: " + e.getMessage());
            return false;
        }
    }

    public boolean saveAccountWithOpeningTransaction(
            int customerId,
            Account account,
            Transaction transaction) {

        String accountSql = """
            INSERT INTO accounts (
                customer_id, branch, account_number, account_type,
                balance, interest_rate, employer_name,
                employer_address, minimum_deposit
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        String transactionSql = """
            INSERT INTO transactions (
                transaction_id, account_id, transaction_type,
                amount, transaction_date
            )
            SELECT ?, account_id, ?, ?, ?
            FROM accounts
            WHERE customer_id = ?
            AND account_number = ?
            """;

        try (Connection connection = DatabaseConnection.connect()) {

            if (connection == null) return false;

            connection.setAutoCommit(false);

            try {
                try (PreparedStatement statement =
                             connection.prepareStatement(accountSql)) {

                    setAccountDetails(statement, customerId, account);
                    statement.executeUpdate();
                }

                try (PreparedStatement statement =
                             connection.prepareStatement(transactionSql)) {

                    statement.setString(1, transaction.getTransactionId());
                    statement.setString(2, transaction.getTransactionType());
                    statement.setDouble(3, transaction.getAmount());
                    statement.setTimestamp(
                        4, new Timestamp(
                            transaction.getTransactionDate().getTime()
                        )
                    );
                    statement.setInt(5, customerId);
                    statement.setString(6, account.getAccountNumber());

                    if (statement.executeUpdate() != 1) {
                        throw new SQLException(
                            "Opening transaction could not be saved."
                        );
                    }
                }

                connection.commit();
                return true;

            } catch (Exception e) {
                connection.rollback();
                System.out.println("Account opening failed: " + e.getMessage());
                return false;

            } finally {
                connection.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
            return false;
        }
    }

    public void viewCustomerAccounts(int customerId) {

        String sql = """
            SELECT account_number, account_type, balance, branch
            FROM accounts
            WHERE customer_id = ?
            """;

        try (Connection connection = DatabaseConnection.connect()) {

            if (connection == null) return;

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setInt(1, customerId);

                try (ResultSet result = statement.executeQuery()) {
                    while (result.next()) {
                        System.out.println("Account Number: "
                                + result.getString("account_number"));
                        System.out.println("Account Type: "
                                + result.getString("account_type"));
                        System.out.println("Balance: BWP "
                                + result.getDouble("balance"));
                        System.out.println("Branch: "
                                + result.getString("branch"));
                        System.out.println("----------------------");
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Account retrieval failed: " + e.getMessage());
        }
    }

    public int getAccountId(int customerId, String accountNumber) {

        String sql = """
            SELECT account_id
            FROM accounts
            WHERE customer_id = ?
            AND account_number = ?
            """;

        try (Connection connection = DatabaseConnection.connect()) {

            if (connection == null) return -1;

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setInt(1, customerId);
                statement.setString(2, accountNumber);

                try (ResultSet result = statement.executeQuery()) {
                    if (result.next()) {
                        return result.getInt("account_id");
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Account ID retrieval failed: " + e.getMessage());
        }

        return -1;
    }

    // Update balance and record transaction for the web application
    public boolean updateBalanceAndRecordTransaction(
            int customerId,
            String accountNumber,
            double newBalance,
            Transaction transaction) {

        if (customerId <= 0
                || accountNumber == null
                || accountNumber.isBlank()
                || !Double.isFinite(newBalance)
                || newBalance < 0
                || transaction == null) {
            return false;
        }

        String updateSql = """
            UPDATE accounts
            SET balance = ?
            WHERE customer_id = ?
            AND account_number = ?
            """;

        String insertSql = """
            INSERT INTO transactions (
                transaction_id, account_id, transaction_type,
                amount, transaction_date
            )
            SELECT ?, account_id, ?, ?, ?
            FROM accounts
            WHERE customer_id = ?
            AND account_number = ?
            """;

        try (Connection connection = DatabaseConnection.connect()) {

            if (connection == null) return false;

            connection.setAutoCommit(false);

            try {
                try (PreparedStatement statement =
                             connection.prepareStatement(updateSql)) {

                    statement.setDouble(1, newBalance);
                    statement.setInt(2, customerId);
                    statement.setString(3, accountNumber);

                    if (statement.executeUpdate() != 1) {
                        connection.rollback();
                        return false;
                    }
                }

                try (PreparedStatement statement =
                             connection.prepareStatement(insertSql)) {

                    statement.setString(1, transaction.getTransactionId());
                    statement.setString(2, transaction.getTransactionType());
                    statement.setDouble(3, transaction.getAmount());
                    statement.setTimestamp(
                        4, new Timestamp(
                            transaction.getTransactionDate().getTime()
                        )
                    );
                    statement.setInt(5, customerId);
                    statement.setString(6, accountNumber);

                    if (statement.executeUpdate() != 1) {
                        connection.rollback();
                        return false;
                    }
                }

                connection.commit();
                return true;

            } catch (SQLException e) {
                connection.rollback();
                System.out.println("Transaction failed: " + e.getMessage());
                return false;

            } finally {
                connection.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.out.println("Account operation failed: " + e.getMessage());
            return false;
        }
    }

    // Backward-compatible method for the JavaFX application
    public boolean updateBalanceAndRecordTransaction(
            String accountNumber,
            double newBalance,
            Transaction transaction) {

        if (accountNumber == null || accountNumber.isBlank()) {
            return false;
        }

        int customerId = -1;

        String sql = """
            SELECT customer_id
            FROM accounts
            WHERE account_number = ?
            """;

        try (Connection connection = DatabaseConnection.connect()) {

            if (connection == null) return false;

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setString(1, accountNumber);

                try (ResultSet result = statement.executeQuery()) {
                    if (result.next()) {
                        customerId = result.getInt("customer_id");
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Customer lookup failed: " + e.getMessage());
            return false;
        }

        if (customerId <= 0) return false;

        return updateBalanceAndRecordTransaction(
            customerId,
            accountNumber,
            newBalance,
            transaction
        );
    }

    // Load one account belonging to a customer
    public Account loadAccount(int customerId, String accountNumber) {

        String sql = """
            SELECT branch, account_number, account_type, balance,
                   employer_name, employer_address
            FROM accounts
            WHERE customer_id = ?
            AND account_number = ?
            """;

        try (Connection connection = DatabaseConnection.connect()) {

            if (connection == null) return null;

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setInt(1, customerId);
                statement.setString(2, accountNumber);

                try (ResultSet result = statement.executeQuery()) {

                    if (!result.next()) return null;

                    String branch = result.getString("branch");
                    String type = result.getString("account_type");
                    double balance = result.getDouble("balance");

                    switch (type) {
                        case "SavingsAccount":
                            return new SavingsAccount(
                                branch, accountNumber, balance
                            );

                        case "ChequeAccount":
                            return new ChequeAccount(
                                branch, accountNumber, balance, true,
                                result.getString("employer_name"),
                                result.getString("employer_address")
                            );

                        case "InvestementAccount":
                            return new InvestementAccount(
                                branch, accountNumber, balance
                            );

                        default:
                            throw new IllegalArgumentException(
                                "Unknown account type: " + type
                            );
                    }
                }
            }

        } catch (Exception e) {
            System.out.println("Account loading failed: " + e.getMessage());
        }

        return null;
    }

    // Load all accounts belonging to a customer
    public List<Account> loadCustomerAccounts(int customerId) {

        List<Account> accounts = new ArrayList<>();

        String sql = """
            SELECT account_number
            FROM accounts
            WHERE customer_id = ?
            ORDER BY account_id
            """;

        try (Connection connection = DatabaseConnection.connect()) {

            if (connection == null) return accounts;

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setInt(1, customerId);

                try (ResultSet result = statement.executeQuery()) {

                    while (result.next()) {
                        String accountNumber =
                            result.getString("account_number");

                        Account account =
                            loadAccount(customerId, accountNumber);

                        if (account != null) {
                            accounts.add(account);
                        }
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Customer account loading failed: "
                    + e.getMessage());
        }

        return accounts;
    }

    // Retrieve transaction history for one customer's account
    public List<Transaction> getTransactionHistory(
            int customerId,
            String accountNumber) {

        List<Transaction> transactions = new ArrayList<>();

        String sql = """
            SELECT t.transaction_id,
                   t.transaction_type,
                   t.amount,
                   t.transaction_date
            FROM transactions t
            INNER JOIN accounts a
                ON t.account_id = a.account_id
            WHERE a.customer_id = ?
            AND a.account_number = ?
            ORDER BY t.transaction_date DESC
            """;

        try (Connection connection = DatabaseConnection.connect()) {

            if (connection == null) return transactions;

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setInt(1, customerId);
                statement.setString(2, accountNumber);

                try (ResultSet result = statement.executeQuery()) {

                    while (result.next()) {
                        Timestamp timestamp =
                            result.getTimestamp("transaction_date");

                        if (timestamp == null) continue;

                        transactions.add(new Transaction(
                            result.getString("transaction_id"),
                            result.getString("transaction_type"),
                            result.getDouble("amount"),
                            new java.util.Date(timestamp.getTime())
                        ));
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Transaction history failed: "
                    + e.getMessage());
        }

        return transactions;
    }
}