package interest;

import accounts.BankAccount;
import accounts.SavingAccount;
import accounts.services.IBankAccountService;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import currency.MoneyFormatter;
import transfer.DepositTransferService;

import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

@Singleton
public class InterestService {

    private final IBankAccountService bankAccountService;
    private final InterestCalculatorService interestCalculatorService;
    private final DepositTransferService depositTransferService;
    private final MoneyFormatter money;

    @Inject
    public InterestService(IBankAccountService bankAccountService,
                           InterestCalculatorService interestCalculatorService,
                           DepositTransferService depositTransferService,
                           MoneyFormatter money) {
        this.bankAccountService = bankAccountService;
        this.interestCalculatorService = interestCalculatorService;
        this.depositTransferService = depositTransferService;
        this.money = money;
    }

    public void applyInterestToSavingAccounts() {
        System.out.println("\n--- Úročení spořících účtů " + LocalTime.now().truncatedTo(ChronoUnit.SECONDS) + " ---");

        for (BankAccount account : bankAccountService.getBankAccounts()) {
            if (account instanceof SavingAccount) {
                applyInterest((SavingAccount) account);
            }
        }
    }

    private void applyInterest(SavingAccount account) {
        InterestCalculation calculation = interestCalculatorService.calculate(account);

        if (calculation.getAmountToCredit() <= 0) {
            return;
        }

        depositTransferService.deposit(account, calculation.getAmountToCredit());

        System.out.println("Účet " + account.getAccountNumber()
                + " | úrok: " + money.format(calculation.getInterest(), account.getCurrency())
                + " | daň: " + money.format(calculation.getTax(), account.getCurrency())
                + " | připsáno: " + money.format(calculation.getAmountToCredit(), account.getCurrency())
                + " | nový zůstatek: " + money.format(account.getBalance(), account.getCurrency()));
    }
}
