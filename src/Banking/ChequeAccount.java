
package banking;

public class ChequeAccount extends Account {

    private String employerName;
    private String employerAddress;

    public ChequeAccount(String branch, String accountNumber,
                         double balance, boolean employed,
                         String employerName, String employerAddress) {

        super(branch, accountNumber, balance);

        if (!employed) {
            throw new IllegalArgumentException(
                "Only employed customers can open cheque accounts."
            );
        }

        if (employerName == null || employerName.isBlank()
                || employerAddress == null || employerAddress.isBlank()) {
            throw new IllegalArgumentException(
                "Employer name and address are required."
            );
        }

        this.employerName = employerName;
        this.employerAddress = employerAddress;
    }

    @Override
    public double calculateInterest() {
        return 0.0;
    }

    @Override
    public void deposit(double amount) {
        super.deposit(amount);
    }

    @Override
    public void withdraw(double amount) {
        super.withdraw(amount);
    }

    public String getEmployerName() {
        return employerName;
    }

    public String getEmployerAddress() {
        return employerAddress;
    }
}
