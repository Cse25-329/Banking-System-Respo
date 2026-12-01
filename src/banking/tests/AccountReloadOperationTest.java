
package banking;

public class AccountReloadOperationTest {

    public static void main(String[] args) {

        // 1. Find customer
        CustomerDAO customerDAO = new CustomerDAO();

        int customerId =
            customerDAO.getCustomerId("peter123");

        if (customerId == -1) {
            System.out.println("Customer not found.");
            return;
        }

        // 2. Load account directly from database
        AccountDAO accountDAO = new AccountDAO();

        Account account = accountDAO.loadAccount(
            customerId, "DBCA001"
        );

        if (account == null) {
            System.out.println("Account loading failed.");
            return;
        }

        // 3. Create database-enabled controller
        Customer customer = new Customer(
            "Peter", "Jones", "Male",
            "peter123", "password123"
        );

        AccountController controller =
            new AccountController(customer, customerId);

        System.out.println("\n===== RELOADED ACCOUNT TEST =====");

        double openingBalance = controller.viewBalance(account);

        System.out.println("Opening balance: BWP " + openingBalance);

        // 4. Deposit BWP 100
        controller.deposit(account, 100);

        System.out.println("After deposit: BWP " +
            controller.viewBalance(account));

        // 5. Load the account again from SQLite
        Account reloadedAccount = accountDAO.loadAccount(
            customerId, "DBCA001"
        );

        if (reloadedAccount == null) {
            System.out.println("Reload verification failed.");
            return;
        }

        System.out.println("Balance after reloading: BWP " +
            reloadedAccount.viewBalance());

        // 6. Verify persistence
        if (Math.abs(
                controller.viewBalance(account)
                - reloadedAccount.viewBalance()) < 0.001) {

            System.out.println(
                "\nSUCCESS: Updated balance persisted in SQLite."
            );

        } else {
            System.out.println(
                "\nFAILED: Balance mismatch detected."
            );
        }
    }
}
