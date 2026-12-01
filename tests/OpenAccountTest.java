package banking;

public class OpenAccountTest {

    public static void main(String[] args) {

        System.out.println("===== OPEN ACCOUNT TEST =====");

        int customerId = 1;

        AccountDAO accountDAO = new AccountDAO();

        Account account = new SavingsAccount(
            "Gaborone",
            "TESTSA001",
            1000.00
        );

        Transaction openingTransaction = new Transaction(
            "OPENING_DEPOSIT",
            1000.00
        );

        boolean saved = accountDAO.saveAccountWithOpeningTransaction(
            customerId,
            account,
            openingTransaction
        );

        if (saved) {
            System.out.println("Account opened successfully.");
            System.out.println("Account Number: " + account.getAccountNumber());
            System.out.println("Opening Balance: BWP " + account.viewBalance());
            System.out.println("Opening Transaction ID: "
                    + openingTransaction.getTransactionId());
        } else {
            System.out.println("Account opening failed.");
        }
    }
}