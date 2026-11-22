package banking;

public class CustomerDAOTest {

    public static void main(String[] args) {

        CustomerDAO customerDAO = new CustomerDAO();

        Customer customer = new Customer(
            "Peter",
            "Jones",
            "Male",
            "peter456",
            "password123"
        );

        // Register customer
        boolean registered =
            customerDAO.registerCustomer(customer, "password123");

        System.out.println("Registration result: " + registered);

        // Test login
        boolean login =
            customerDAO.loginCustomer("peter123", "password123");

        System.out.println("Login result: " + login);

        // Test incorrect password
        boolean wrongLogin =
            customerDAO.loginCustomer("peter123", "wrongpass");

        System.out.println("Wrong password rejected: " + !wrongLogin);
    }
}