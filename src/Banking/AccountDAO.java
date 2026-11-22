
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

    // Set account-specific database fields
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

    // Save a new account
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

                System.out.println("Account saved successfully.");
                return true;
            }

        } catch (SQLException e) {
            System.out.println("Account saving failed: " + e.getMessage());
            return false;
        }
    }

    // Save account and opening transaction atomically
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

                try (PreparedStatement accountStatement =
                             connection.prepareStatement(accountSql)) {

                    setAccountDetails(accountStatement, customerId, account);
                    accountStatement.executeUpdate();
                }

                try (PreparedStatement transactionStatement =
                             connection.prepareStatement(transactionSql)) {

                    transactionStatement.setString(
                        1, transaction.getTransactionId()
                    );
                    transactionStatement.setString(
                        2, transaction.getTransactionType()
                    );
                    transactionStatement.setDouble(
                        3, transaction.getAmount()
                    );
                    transactionStatement.setTimestamp(
                        4, new Timestamp(
                            transaction.getTransactionDate().getTime()
                        )
                    );
                    transactionStatement.setInt(5, customerId);
                    transactionStatement.setString(
                        6, account.getAccountNumber()
                    );

                    int inserted = transactionStatement.executeUpdate();

                    if (inserted != 1) {
                        throw new SQLException(
                            "Opening transaction could not be saved."
                        );
                    }
                }

                connection.commit();

                System.out.println(
                    "Account and opening transaction saved successfully."
                );
                return true;

            } catch (Exception e) {

                connection.rollback();

                System.out.println(
                    "Account opening rolled back: " + e.getMessage()
                );
                return false;

            } finally {
                connection.setAutoCommit(true);
            }

        } catch (SQLException e) {

            System.out.println(
                "Account opening failed: " + e.getMessage()
            );
            return false;
        }
    }

    // Retrieve customer accounts (console display)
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
                        System.out.println("Account Number: " +
                                result.getString("account_number"));
                        System.out.println("Account Type: " +
                                result.getString("account_type"));
                        System.out.println("Balance: BWP " +
                                result.getDouble("balance"));
                        System.out.println("Branch: " +
                                result.getString("branch"));
                        System.out.println("----------------------");
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Account retrieval failed: " + e.getMessage());
        }
    }

    // Retrieve database account ID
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
            System.out.println(
                "Account ID retrieval failed: " + e.getMessage()
            );
        }

        return -1;
    }

    // Update balance and record transaction together
    public boolean updateBalanceAndRecordTransaction(
            String accountNumber,
            double newBalance,
            Transaction transaction) {

        String updateSql = """
            UPDATE accounts
            SET balance = ?
            WHERE account_number = ?
            """;

        String insertSql = """
            INSERT INTO transactions (
                transaction_id, account_id, transaction_type,
                amount, transaction_date
            )
            SELECT ?, account_id, ?, ?, ?
            FROM accounts
            WHERE account_number = ?
            """;

        try (Connection connection = DatabaseConnection.connect()) {

            if (connection == null) return false;

            connection.setAutoCommit(false);

            try (PreparedStatement updateStatement =
                         connection.prepareStatement(updateSql);
                 PreparedStatement insertStatement =
                         connection.prepareStatement(insertSql)) {

                updateStatement.setDouble(1, newBalance);
                updateStatement.setString(2, accountNumber);

                if (updateStatement.executeUpdate() != 1) {
                    connection.rollback();
                    return false;
                }

                insertStatement.setString(
                    1, transaction.getTransactionId()
                );
                insertStatement.setString(
                    2, transaction.getTransactionType()
                );
                insertStatement.setDouble(
                    3, transaction.getAmount()
                );
                insertStatement.setTimestamp(
                    4, new Timestamp(
                        transaction.getTransactionDate().getTime()
                    )
                );
                insertStatement.setString(5, accountNumber);

                if (insertStatement.executeUpdate() != 1) {
                    connection.rollback();
                    return false;
                }

                connection.commit();

                System.out.println(
                    "Balance updated and transaction recorded."
                );
                return true;

            } catch (SQLException e) {
                connection.rollback();
                throw e;

            } finally {
                connection.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.out.println(
                "Account operation failed: " + e.getMessage()
            );
            return false;
        }
    }

    // Load one account from the database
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
            System.out.println(
                "Account loading failed: " + e.getMessage()
            );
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
            System.out.println(
                "Customer account loading failed: " + e.getMessage()
            );
        }

        return accounts;
    }
}
