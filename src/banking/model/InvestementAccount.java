
package banking;

public class InvestementAccount extends Account implements InterestBearing {

    private double interestRate;
    private double minimumDeposit;

    public InvestementAccount(String branch, String accountNumber,
                              double initialDeposit) {

        super(branch, accountNumber, validateDeposit(initialDeposit));

        this.interestRate = 0.05;
        this.minimumDeposit = 500.00;
    }

    private static double validateDeposit(double amount) {
        if (amount < 500.00) {
            throw new IllegalArgumentException(
                "Minimum opening deposit is BWP 500."
            );
        }

        return amount;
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

        System.out.println("Investment interest paid: BWP " + interest);
    }

    @Override
    public void withdraw(double amount) {
        super.withdraw(amount);
    }

    public double getInterestRate() {
        return interestRate;
    }

    public double getMinimumDeposit() {
        return minimumDeposit;
    }
}
