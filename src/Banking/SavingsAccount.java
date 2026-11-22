
package banking;

public class SavingsAccount extends Account implements InterestBearing {

    private double interestRate;

    public SavingsAccount(String branch, String accountNumber, double balance) {
        super(branch, accountNumber, balance);
        this.interestRate = 0.0005; // 0.05% monthly
    }

    @Override
    public double calculateInterest() {
        return viewBalance() * interestRate;
    }
    @Override
    public void payInterest() {
        double interest = calculateInterest();

        addToBalance(interest);
        recordInterest(interest);

        System.out.println("Savings interest paid: BWP " + interest);
    }
    
    @Override
    public void withdraw(double amount) {
        throw new UnsupportedOperationException(
            "Withdrawals are not allowed on savings accounts."
        );
    }
}
