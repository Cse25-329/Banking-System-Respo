
package banking;

import java.util.Date;
import java.util.UUID;

public class Transaction {

    private String transactionId;
    private String transactionType;
    private double amount;
    private Date transactionDate;

    // Constructor for creating a new transaction
    public Transaction(String transactionType, double amount) {
        this.transactionId = UUID.randomUUID().toString();
        this.transactionType = transactionType;
        this.amount = amount;
        this.transactionDate = new Date();
    }

    // Overloaded constructor for retrieving a transaction from the database
    public Transaction(String transactionId, String transactionType,
                       double amount, Date transactionDate) {
        this.transactionId = transactionId;
        this.transactionType = transactionType;
        this.amount = amount;
        this.transactionDate = new Date(transactionDate.getTime());
    }

    public void recordTransaction() {
        System.out.println("Transaction recorded successfully.");
    }

    public String getTransactionDetails() {
        return "Transaction ID: " + transactionId
                + "\nTransaction Type: " + transactionType
                + "\nAmount: BWP " + amount
                + "\nDate: " + transactionDate;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public double getAmount() {
        return amount;
    }

    public Date getTransactionDate() {
        return new Date(transactionDate.getTime());
    }
}
