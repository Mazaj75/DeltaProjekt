import accounts.BankAccount;
import accounts.StudentAccount;
import accounts.serialization.BankAccountGsonSerializer;
import accounts.serialization.BankAccountJsonSerializer;
import accounts.serialization.BankAccountXmlSerializer;
import accounts.services.IBankAccountService;
import com.google.inject.Inject;
import currency.Currency;
import currency.MoneyFormatter;
import history.Transaction;
import history.TransferLoggerService;
import interest.InterestScheduler;
import interest.InterestService;
import notifier.NotifierService;
import person.AccountOwner;
import person.services.AccountOwnerService;
import transfer.AccountTransferService;
import transfer.DepositTransferService;
import transfer.WithdrawTransferService;

import java.time.Duration;

public class App {

    private static final Duration INTEREST_INTERVAL = Duration.ofMinutes(1);

    private static final boolean USE_WISP = false;

    @Inject
    private AccountOwnerService accountOwnerService;

    @Inject
    private NotifierService notifierService;

    @Inject
    private IBankAccountService bankAccountService;

    @Inject
    private BankAccountXmlSerializer bankAccountXmlSerializer;

    @Inject
    private BankAccountJsonSerializer bankAccountJsonSerializer;

    @Inject
    private BankAccountGsonSerializer bankAccountGsonSerializer;

    @Inject
    private DepositTransferService depositTransferService;

    @Inject
    private WithdrawTransferService withdrawTransferService;

    @Inject
    private AccountTransferService accountTransferService;

    @Inject
    private TransferLoggerService transferLoggerService;

    @Inject
    private MoneyFormatter money;

    @Inject
    private InterestService interestService;

    @Inject
    private InterestScheduler interestScheduler;

    public void run() {

        System.out.println("=== VYTVOŘENÍ ÚČTŮ ===");

        AccountOwner jakub = this.accountOwnerService.createAccountOwner("Jakub", "Mazal");
        AccountOwner jan = this.accountOwnerService.createAccountOwner("Jan", "Novak");

        BankAccount bankAccount = bankAccountService.createCurrentBankAccount(jakub, 500, Currency.CZK);
        BankAccount studentAccount = bankAccountService.createStudentBankAccount(jan, 500, Currency.EUR, "Delta");
        BankAccount savingAccount = bankAccountService.createSavingBankAccount(jan, 1000, Currency.EUR);
        BankAccount businessAccount = bankAccountService.createBusinessBankAccount(jakub, 10000, Currency.CZK);

        this.notifierService.notify("Vytvořeno účtů: " + bankAccountService.getBankAccounts().size());

        printAccounts();

        System.out.println("\n=== SERIALIZACE ===");

        System.out.println("XML:      " + this.bankAccountXmlSerializer.serialize(bankAccount));
        System.out.println("XML all:  " + this.bankAccountXmlSerializer.serializeAll(bankAccountService.getBankAccounts()));
        System.out.println("JSON:     " + this.bankAccountJsonSerializer.serialize(bankAccount));
        System.out.println("JSON all: " + this.bankAccountJsonSerializer.serializeAll(bankAccountService.getBankAccounts()));
        System.out.println("GSON all: " + this.bankAccountGsonSerializer.serializeAll(bankAccountService.getBankAccounts()));

        System.out.println("\n=== VKLADY A VÝBĚRY ===");

        printBalance(bankAccount);

        this.depositTransferService.deposit(bankAccount, 400);
        this.depositTransferService.deposit(bankAccount, 100);
        this.depositTransferService.deposit(bankAccount, 200);
        this.depositTransferService.deposit(bankAccount, 600);

        printBalance(bankAccount);

        this.withdrawTransferService.withdraw(bankAccount, 300);
        this.withdrawTransferService.withdraw(bankAccount, 300);
        this.withdrawTransferService.withdraw(bankAccount, 100);
        this.withdrawTransferService.withdraw(bankAccount, 50);
        this.withdrawTransferService.withdraw(bankAccount, 400);

        printBalance(bankAccount);

        System.out.println("\n=== PŘEVODY ===");

        this.depositTransferService.deposit(studentAccount, 1000);
        this.withdrawTransferService.withdraw(businessAccount, 1000);
        this.accountTransferService.transfer(businessAccount, studentAccount, 2000);

        printAccounts();

        System.out.println("\n=== HISTORIE VŠECH TRANSAKCÍ ===");
        transferLoggerService.getAllTransactions().forEach(this::printTransaction);

        System.out.println("\n=== HISTORIE STUDENTSKÉHO ÚČTU " + studentAccount.getAccountNumber() + " ===");
        transferLoggerService.getTransactionsForAccount(studentAccount.getAccountNumber())
                .forEach(this::printTransaction);

        runInterestEveryMinute();
    }

    private void runInterestEveryMinute() {
        System.out.println("\n=== ÚROČENÍ KAŽDOU MINUTU (" + (USE_WISP ? "Wisp" : "while (true)") + ") ===");

        if (USE_WISP) {
            interestScheduler.start(INTEREST_INTERVAL);
            return;
        }

        while (true) {
            interestService.applyInterestToSavingAccounts();

            try {
                Thread.sleep(INTEREST_INTERVAL.toMillis());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    private void printAccounts() {
        System.out.println("Počet uložených účtů: " + bankAccountService.getBankAccounts().size());

        for (BankAccount account : bankAccountService.getBankAccounts()) {
            String line = account.getClass().getSimpleName() + " " + account.getAccountNumber()
                    + " balance: " + money.format(account.getBalance(), account.getCurrency());

            if (account instanceof StudentAccount) {
                line += " | school: " + ((StudentAccount) account).getSchoolName();
            }

            System.out.println(line);
        }
    }

    private void printBalance(BankAccount bankAccount) {
        System.out.println("balance: " + money.format(bankAccount.getBalance(), bankAccount.getCurrency()));
    }

    private void printTransaction(Transaction t) {
        System.out.println(t.getTimestamp() + " | " + t.getType()
                + " | z: " + (t.getSourceAccountNumber() == null ? "-" : t.getSourceAccountNumber())
                + " | na: " + (t.getTargetAccountNumber() == null ? "-" : t.getTargetAccountNumber())
                + " | částka: " + money.format(t.getAmount(), t.getCurrency())
                + " | poplatek: " + money.format(t.getFee(), t.getCurrency())
                + " | bonus: " + money.format(t.getBonus(), t.getCurrency())
                + " | id: " + t.getId());
    }
}
