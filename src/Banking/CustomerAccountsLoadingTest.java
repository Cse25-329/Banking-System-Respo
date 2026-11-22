
package banking;

import java.util.List;

public class CustomerAccountsLoadingTest {

    public static void main(String[] args) {

        // Find customer
        int customerId =
            new CustomerDAO().getCustomerId("peter123");

        if (customerId == -1) {
            System.out.println("Customer not found.");
            return;
        }

        // Load all customer accounts
        AccountDAO accountDAO = new AccountDAO();

        List<Account> accounts =
            accountDAO.loadCustomerAccounts(customerId);

        System.out.println("\n===== CUSTOMER ACCOUNTS =====");

        if (accounts.isEmpty()) {
            System.out.println("No accounts found.");
            return;
        }

        // Display every loaded account
        for (Account account : accounts) {

            System.out.println("Account Number: " +
                account.getAccountNumber());

            System.out.println("Account Type: " +
                account.getClass().getSimpleName());

            System.out.println("Branch: " +
                account.getBranch());

            System.out.println("Balance: BWP " +
                account.viewBalance());

            System.out.println("----------------------------");
        }

        System.out.println("Total accounts loaded: " +
            accounts.size());

        System.out.println(
            "\nSUCCESS: Customer accounts loaded from SQLite."
        );
    }
}
