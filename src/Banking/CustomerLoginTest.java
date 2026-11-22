
package banking;

public class CustomerLoginTest {

    public static void main(String[] args) {

        CustomerDAO customerDAO = new CustomerDAO();

        String username = "peter123";
        String password = "password123";

        System.out.println("===== CUSTOMER LOGIN TEST =====");

        boolean valid =
            customerDAO.loginCustomer(username, password);

        if (valid) {

            Customer customer =
                customerDAO.getCustomer(username);

            int customerId =
                customerDAO.getCustomerId(username);

            System.out.println("Login successful!");
            System.out.println(
                "Customer: " + customer.getFirstname()
                + " " + customer.getSurname()
            );
            System.out.println("Customer ID: " + customerId);

            AccountController controller =
                new AccountController(customer, customerId);

            System.out.println(
                "Accounts loaded: "
                + controller.loadCustomerAccounts().size()
            );

        } else {
            System.out.println("Login failed!");
        }
    }
}
