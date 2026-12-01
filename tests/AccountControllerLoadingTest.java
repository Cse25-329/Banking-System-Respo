package banking;

import java.util.List;

public class AccountControllerLoadingTest {

    public static void main(String[] args) {

        Customer customer = new Customer(
            "Peter", "Jones", "Male",
            "peter123", "password123"
        );

        int customerId =
            new CustomerDAO().getCustomerId("peter123");

        if (customerId == -1) {
            System.out.println("Customer not found.");
            return;
        }

        AccountController controller =
            new AccountController(customer, customerId);

        List<Account> accounts =
            controller.loadCustomerAccounts();

        System.out.println("\n===== CONTROLLER ACCOUNT TEST =====");

        for (Account account : accounts) {
            System.out.println(
                account.getClass().getSimpleName()
                + " | " + account.getAccountNumber()
                + " | BWP " + account.viewBalance()
            );
        }

        System.out.println(
            "\nTotal accounts: " + accounts.size()
        );
    }
}