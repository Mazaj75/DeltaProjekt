package interest;

import accounts.SavingAccount;
import com.google.inject.Singleton;

@Singleton
public class InterestCalculatorService {

    private static final double INTEREST_TAX_RATE = 0.15;

    public InterestCalculation calculate(SavingAccount account) {
        double interest = calculateInterest(account);
        double tax = calculateTax(interest);
        double amountToCredit = interest - tax;

        return new InterestCalculation(interest, tax, amountToCredit);
    }

    private double calculateInterest(SavingAccount account) {
        if (account.getBalance() <= 0) {
            return 0;
        }

        return account.getBalance() * account.getInterestRate();
    }

    private double calculateTax(double interest) {
        return interest * INTEREST_TAX_RATE;
    }
}
