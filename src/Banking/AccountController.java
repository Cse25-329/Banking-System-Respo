
package banking;

import java.util.List;

public class AccountController {

    private Customer customer;
    private AccountDAO accountDAO;
    private TransactionDAO transactionDAO;
    private int customerId;

    // Constructor for in-memory operations
    public AccountController(Customer customer) {
        this.customer = customer;
        this.accountDAO = new AccountDAO();
        this.transactionDAO = new TransactionDAO();
        this.customerId = -1;
    }

    // Constructor for database operations
    public AccountController(Customer customer, int customerId) {
        this.customer = customer;
        this.accountDAO = new AccountDAO();
        this.transactionDAO = new TransactionDAO();
        this.customerId = customerId;
    }

    // Get logged-in customer ID
    public int getCustomerId() {
        return customerId;
    }

    // Customer login
    public boolean login(String username, String password) {
        return customer.login(username, password);
    }

    // Load all customer accounts
    public List<Account> loadCustomerAccounts() {

        if (customerId == -1) {
            return customer.viewAccounts();
        }

        return accountDAO.loadCustomerAccounts(customerId);
    }

    // Open account and record opening deposit
    public void openAccount(Account account) {

        if (account == null) {
            throw new IllegalArgumentException(
                "Account cannot be null."
            );
        }

        if (account.viewBalance() <= 0) {
            throw new IllegalArgumentException(
                "Opening deposit must be greater than zero."
            );
        }

        Transaction transaction =
            new Transaction(
                "OPENING_DEPOSIT",
                account.viewBalance()
            );

        if (customerId != -1) {

            boolean saved =
                accountDAO.saveAccountWithOpeningTransaction(
                    customerId,
                    account,
                    transaction
                );

            if (!saved) {
                throw new IllegalStateException(
                    "Account opening failed. No account was created."
                );
            }
        }

        // Record transaction in the Java object
        account.recordOpeningDeposit(transaction);

        customer.addAccount(account);
    }

    // Deposit money
    public void deposit(Account account, double amount) {

        if (account == null) {
            throw new IllegalArgumentException(
                "Please select an account."
            );
        }

        if (amount <= 0) {
            throw new IllegalArgumentException(
                "Deposit must be greater than zero."
            );
        }

        Transaction transaction =
            new Transaction("DEPOSIT", amount);

        if (customerId != -1) {

            double newBalance = account.viewBalance() + amount;

            boolean updated =
                accountDAO.updateBalanceAndRecordTransaction(
                    account.getAccountNumber(),
                    newBalance,
                    transaction
                );

            if (!updated) {
                throw new IllegalStateException(
                    "Database deposit failed."
                );
            }

            account.deposit(amount, transaction);

        } else {
            account.deposit(amount);
        }
    }

    // Withdraw money
    public void withdraw(Account account, double amount) {

        if (account == null) {
            throw new IllegalArgumentException(
                "Please select an account."
            );
        }

        if (amount <= 0) {
            throw new IllegalArgumentException(
                "Withdrawal must be greater than zero."
            );
        }

        if (account instanceof SavingsAccount) {
            throw new UnsupportedOperationException(
                "Withdrawals are not allowed on savings accounts."
            );
        }

        if (amount > account.viewBalance()) {
            throw new IllegalArgumentException(
                "Insufficient funds."
            );
        }

        Transaction transaction =
            new Transaction("WITHDRAWAL", amount);

        if (customerId != -1) {

            double newBalance = account.viewBalance() - amount;

            boolean updated =
                accountDAO.updateBalanceAndRecordTransaction(
                    account.getAccountNumber(),
                    newBalance,
                    transaction
                );

            if (!updated) {
                throw new IllegalStateException(
                    "Database withdrawal failed."
                );
            }

            account.withdraw(amount, transaction);

        } else {
            account.withdraw(amount);
        }
    }

    // View account balance
    public double viewBalance(Account account) {
        return account.viewBalance();
    }

    // View transaction history
    public List<Transaction> viewTransactions(Account account) {

        if (customerId == -1) {
            return account.viewTransactions();
        }

        int accountId = accountDAO.getAccountId(
            customerId,
            account.getAccountNumber()
        );

        if (accountId == -1) {
            throw new IllegalStateException(
                "Account could not be found in the database."
            );
        }

        return transactionDAO.getTransactions(accountId);
    }
}
