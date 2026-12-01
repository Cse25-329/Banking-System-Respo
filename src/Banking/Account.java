
package banking;

import java.util.ArrayList;
import java.util.List;

public abstract class Account {

    private String branch;
    private String accountNumber;
    private double balance;

    private List<Transaction> transactions;

    public Account(String branch, String accountNumber, double balance) {

        if (balance < 0) {
            throw new IllegalArgumentException(
                "Opening balance cannot be negative."
            );
        }

        this.branch = branch;
        this.accountNumber = accountNumber;
        this.balance = balance;
        this.transactions = new ArrayList<>();
    }

    // Normal deposit
    public void deposit(double amount) {
        Transaction transaction =
                new Transaction("DEPOSIT", amount);

        deposit(amount, transaction);
    }

    // Deposit using an existing transaction
    void deposit(double amount, Transaction transaction) {

        if (amount <= 0) {
            throw new IllegalArgumentException(
                "Deposit must be greater than zero."
            );
        }

        balance += amount;
        transaction.recordTransaction();
        transactions.add(transaction);
    }

    // Normal withdrawal
    public void withdraw(double amount) {
        Transaction transaction =
                new Transaction("WITHDRAWAL", amount);

        withdraw(amount, transaction);
    }

    // Withdrawal using an existing transaction
    void withdraw(double amount, Transaction transaction) {

        if (amount <= 0) {
            throw new IllegalArgumentException(
                "Withdrawal must be greater than zero."
            );
        }

        if (amount > balance) {
            throw new IllegalArgumentException(
                "Insufficient funds."
            );
        }

        balance -= amount;
        transaction.recordTransaction();
        transactions.add(transaction);
    }

    public double viewBalance() {
        return balance;
    }

    // Getter for web application and database integration
    public double getBalance() {
        return balance;
    }

    public abstract double calculateInterest();

    protected void addToBalance(double amount) {
        balance += amount;
    }

    // Record interest transaction
    protected void recordInterest(double amount) {

        Transaction transaction =
                new Transaction("INTEREST", amount);

        transaction.recordTransaction();
        transactions.add(transaction);
    }

    // Record opening deposit without changing the balance
    void recordOpeningDeposit(Transaction transaction) {
        transaction.recordTransaction();
        transactions.add(transaction);
    }

    // Return a copy of transaction history
    public List<Transaction> viewTransactions() {
        return new ArrayList<>(transactions);
    }

    public String getBranch() {
        return branch;
    }

    public String getAccountNumber() {
        return accountNumber;
    }
}
