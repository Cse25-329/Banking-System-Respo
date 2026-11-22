package banking;

public class AccountDAOTest {

    public static void main(String[] args) {

        CustomerDAO customerDAO = new CustomerDAO();
        AccountDAO accountDAO = new AccountDAO();

        // Retrieve an existing customer
        int customerId = customerDAO.getCustomerId("peter123");

        if (customerId == -1) {
            System.out.println("Customer not found.");
            return;
        }

        System.out.println("Customer ID: " + customerId);

        // Create and save a savings account
        SavingsAccount savings = new SavingsAccount(
            "Gaborone", "DBSA001", 1000
        );

        boolean saved = accountDAO.saveAccount(customerId, savings);

        System.out.println("Account saved: " + saved);

        // Display saved accounts
        System.out.println("\n===== CUSTOMER ACCOUNTS =====");

        accountDAO.viewCustomerAccounts(customerId);
    }
}