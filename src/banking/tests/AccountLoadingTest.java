
package banking;

public class AccountLoadingTest {

    public static void main(String[] args) {

        int customerId =
            new CustomerDAO().getCustomerId("peter123");

        if (customerId == -1) {
            System.out.println("Customer not found.");
            return;
        }

        AccountDAO accountDAO = new AccountDAO();

        // Load the cheque account from SQLite
        Account account = accountDAO.loadAccount(
            customerId,
            "DBCA001"
        );

        if (account == null) {
            System.out.println("Account loading failed.");
            return;
        }

        System.out.println("\n===== LOADED ACCOUNT =====");

        System.out.println("Account Number: " +
            account.getAccountNumber());

        System.out.println("Account Type: " +
            account.getClass().getSimpleName());

        System.out.println("Branch: " +
            account.getBranch());

        System.out.println("Current Balance: BWP " +
            account.viewBalance());

        System.out.println("\nAccount successfully reconstructed from SQLite.");
    }
}
