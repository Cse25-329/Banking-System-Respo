
package banking;

import java.util.List;

public class TransactionHistoryTest {

    public static void main(String[] args) {

        String username = "peter123";

        // Find customer
        CustomerDAO customerDAO = new CustomerDAO();
        int customerId = customerDAO.getCustomerId(username);

        if (customerId == -1) {
            System.out.println("Customer not found.");
            return;
        }

        // Create a customer object
        Customer customer = new Customer(
            "Peter", "Jones", "Male",
            username, "password123"
        );

        // Find the cheque account
        AccountDAO accountDAO = new AccountDAO();

        int accountId = accountDAO.getAccountId(
            customerId, "DBCA001"
        );

        if (accountId == -1) {
            System.out.println("Cheque account not found.");
            return;
        }

        // Create an account object matching the database balance
        // We will use the known current balance from the database
        ChequeAccount account = new ChequeAccount(
            "Gaborone", "DBCA001", 2100,
            true, "ABC Company", "Gaborone"
        );

        AccountController controller =
            new AccountController(customer, customerId);

        // Retrieve transaction history
        System.out.println("\n===== DATABASE TRANSACTION HISTORY =====");

        List<Transaction> transactions =
            controller.viewTransactions(account);

        if (transactions.isEmpty()) {
            System.out.println("No transactions found.");
        } else {
            for (Transaction transaction : transactions) {
                System.out.println(
                    transaction.getTransactionDetails()
                );
                System.out.println("----------------------");
            }
        }

        System.out.println("\nTotal transactions: " +
            transactions.size());

        System.out.println("\nIntegration test completed.");
    }
}
