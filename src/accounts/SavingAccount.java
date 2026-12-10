package accounts;

import currency.Currency;
import person.AccountOwner;

public class SavingAccount extends BankAccount implements InterestPoint {
    private static final double INTEREST_RATE = 0.05;

    public SavingAccount(AccountOwner accountOwner, double balance, Currency currency) {
        super(accountOwner, balance, currency);
    }

    @Override
    public double getInterestRate() {
        return INTEREST_RATE;
    }
}
