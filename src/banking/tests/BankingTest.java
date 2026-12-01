
package banking;

public class BankingTest {

    public static void main(String[] args) {

        // 1. Create customer
        Customer customer = new Customer(
            "John", "Smith", "Male", "john123", "pass123"
        );

        // 2. Create savings account
        SavingsAccount savings = new SavingsAccount(
            "Gaborone", "SA001", 1000
        );

        customer.addAccount(savings);

        savings.deposit(500);
        savings.payInterest();

        // 3. Create investment account
        InvestementAccount investment = new InvestementAccount(
            "Gaborone", "IA001", 500
        );

        customer.addAccount(investment);

        investment.deposit(500);
        investment.payInterest();

        // 4. Create cheque account
        ChequeAccount cheque = new ChequeAccount(
            "Gaborone", "CA001", 2000,
            true, "ABC Company", "Gaborone"
        );

        customer.addAccount(cheque);

        cheque.deposit(300);
        cheque.withdraw(100);

        // 5. Customer details
        System.out.println("\n===== CUSTOMER DETAILS =====");

        System.out.println("Customer: " + customer.getFirstname());
        System.out.println("Login: " +
            customer.login("john123", "pass123"));

        // 6. Savings account
        System.out.println("\n===== SAVINGS ACCOUNT =====");

        System.out.println("Balance: BWP " + savings.viewBalance());
        System.out.println("Interest: BWP " +
            savings.calculateInterest());
        System.out.println("Transactions: " +
            savings.viewTransactions().size());

        // 7. Investment account
        System.out.println("\n===== INVESTMENT ACCOUNT =====");

        System.out.println("Balance: BWP " +
            investment.viewBalance());
        System.out.println("Interest: BWP " +
            investment.calculateInterest());
        System.out.println("Transactions: " +
            investment.viewTransactions().size());

        // 8. Cheque account
        System.out.println("\n===== CHEQUE ACCOUNT =====");

        System.out.println("Balance: BWP " + cheque.viewBalance());
        System.out.println("Transactions: " +
            cheque.viewTransactions().size());

        // 9. Customer accounts
        System.out.println("\n===== CUSTOMER ACCOUNTS =====");

        System.out.println("Total accounts: " +
            customer.viewAccounts().size());

        // 10. Savings withdrawal test
        System.out.println("\n===== SAVINGS WITHDRAWAL TEST =====");

        try {
            savings.withdraw(100);
        } catch (UnsupportedOperationException e) {
            System.out.println(
                "Savings withdrawal rejected: " + e.getMessage()
            );
        }

        // 11. Investment minimum deposit test
        System.out.println("\n===== INVESTMENT MINIMUM DEPOSIT TEST =====");

        try {
            new InvestementAccount("Gaborone", "IA002", 300);
        } catch (IllegalArgumentException e) {
            System.out.println(
                "Investment rejected: " + e.getMessage()
            );
        }

        // 12. Account controller test
        System.out.println("\n===== ACCOUNT CONTROLLER TEST =====");

        AccountController controller = new AccountController(customer);

        System.out.println("Controller login: " +
            controller.login("john123", "pass123"));

        System.out.println("Selected account balance: BWP " +
            controller.viewBalance(cheque));

        controller.deposit(cheque, 200);

        System.out.println("Balance after controller deposit: BWP " +
            controller.viewBalance(cheque));

        controller.withdraw(cheque, 100);

        System.out.println("Balance after controller withdrawal: BWP " +
            controller.viewBalance(cheque));

        System.out.println("Controller transaction count: " +
            controller.viewTransactions(cheque).size());

        System.out.println("\nAll account tests completed.");
    }
}
