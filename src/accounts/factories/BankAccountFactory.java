package accounts.factories;

import com.google.inject.Inject;
import com.google.inject.Singleton;

import accounts.*;
import accounts.services.AccountNumberGenerator;
import currency.Currency;
import notifier.NotifierService;
import person.AccountOwner;

import java.util.UUID;

@Singleton
public class BankAccountFactory {

    private final AccountNumberGenerator accountNumberGenerator;
    private final NotifierService notifierService;

    @Inject
    public BankAccountFactory(AccountNumberGenerator accountNumberGenerator,
                              NotifierService notifierService) {
        this.accountNumberGenerator = accountNumberGenerator;
        this.notifierService = notifierService;
    }

    public BankAccount createCurrentBankAccount(AccountOwner accountOwner, double balance, Currency currency) {
        BankAccount currentAccount = new CurrentAccount(accountOwner, balance, currency);
        this.initBankAccount(currentAccount);

        return currentAccount;
    }

    public BankAccount createSavingBankAccount(AccountOwner accountOwner, double balance, Currency currency) {
        BankAccount savingAccount = new SavingAccount(accountOwner, balance, currency);
        this.initBankAccount(savingAccount);

        return savingAccount;
    }

    public BankAccount createStudentBankAccount(AccountOwner accountOwner, double balance, Currency currency, String school) {
        BankAccount studentAccount = new StudentAccount(accountOwner, balance, currency, school);
        this.initBankAccount(studentAccount);

        return studentAccount;
    }

    public BankAccount createBusinessBankAccount(AccountOwner accountOwner, double balance, Currency currency) {
        BankAccount businessAccount = new BusinessAccount(accountOwner, balance, currency);
        this.initBankAccount(businessAccount);

        return businessAccount;
    }

    private void initBankAccount(BankAccount bankAccount) {
        bankAccount.setUuid(UUID.randomUUID().toString());
        bankAccount.setAccountNumber(accountNumberGenerator.generate());
        bankAccount.setNotifierService(notifierService);
    }
}
