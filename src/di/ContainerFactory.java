package di;

import accounts.factories.BankAccountFactory;
import accounts.serialization.BankAccountGsonSerializer;
import accounts.serialization.BankAccountJsonSerializer;
import accounts.serialization.BankAccountSerializeFactory;
import accounts.serialization.BankAccountXmlSerializer;
import accounts.services.AccountNumberGenerator;
import accounts.services.BankAccountService;
import accounts.services.IBankAccountService;
import accounts.services.decorators.BankAccountWithLoggerService;
import accounts.services.decorators.BankAccountWithLoggerWithTimeService;
import com.google.gson.Gson;
import currency.Currency;
import currency.CurrencyConverterService;
import currency.MoneyFormatter;
import history.TransactionFactory;
import history.TransferLoggerService;
import interest.InterestCalculatorService;
import interest.InterestScheduler;
import interest.InterestService;
import notifier.ConsoleNotifierService;
import notifier.EmailNotifierService;
import notifier.NotifierService;
import person.factories.AccountOwnerFactory;
import person.services.AccountOwnerService;
import transfer.AccountTransferService;
import transfer.DepositTransferService;
import transfer.WithdrawTransferService;

public class ContainerFactory {

    public static final String PLAIN = "plain";
    public static final String LOGGER = "logger";
    public static final String TIME_LOGGER = "timeLogger";
    public static final String LOGGER_AND_TIME_LOGGER = "loggerAndTimeLogger";

    public static final String EMAIL = "email";

    private static final Currency DISPLAY_CURRENCY = Currency.EUR;

    public Container createContainer() {
        return build(PLAIN);
    }

    public Container createContainerWithLogger() {
        return build(LOGGER);
    }

    private Container build(String defaultAccountServiceVariant) {
        Container container = new Container();

        container.register(NotifierService.class, new ConsoleNotifierService());
        container.register(NotifierService.class, EMAIL, new EmailNotifierService());

        container.register(AccountOwnerFactory.class, new AccountOwnerFactory());
        container.register(AccountOwnerService.class,
                new AccountOwnerService(container.get(AccountOwnerFactory.class)));

        container.register(AccountNumberGenerator.class, new AccountNumberGenerator("0800"));
        container.register(BankAccountFactory.class, new BankAccountFactory(
                container.get(AccountNumberGenerator.class),
                container.get(NotifierService.class)));

        IBankAccountService plain = new BankAccountService(container.get(BankAccountFactory.class));
        IBankAccountService logger = new BankAccountWithLoggerService(plain);
        IBankAccountService timeLogger = new BankAccountWithLoggerWithTimeService(plain);
        IBankAccountService loggerAndTimeLogger = new BankAccountWithLoggerService(timeLogger);

        container.register(IBankAccountService.class, PLAIN, plain);
        container.register(IBankAccountService.class, LOGGER, logger);
        container.register(IBankAccountService.class, TIME_LOGGER, timeLogger);
        container.register(IBankAccountService.class, LOGGER_AND_TIME_LOGGER, loggerAndTimeLogger);
        container.register(IBankAccountService.class,
                container.get(IBankAccountService.class, defaultAccountServiceVariant));

        container.register(CurrencyConverterService.class, new CurrencyConverterService());
        container.register(MoneyFormatter.class, new MoneyFormatter(
                container.get(CurrencyConverterService.class), DISPLAY_CURRENCY));

        container.register(TransactionFactory.class, new TransactionFactory());
        container.register(TransferLoggerService.class, new TransferLoggerService());

        container.register(DepositTransferService.class, new DepositTransferService(
                container.get(TransferLoggerService.class),
                container.get(TransactionFactory.class)));
        container.register(WithdrawTransferService.class, new WithdrawTransferService(
                container.get(TransferLoggerService.class),
                container.get(TransactionFactory.class)));
        container.register(AccountTransferService.class, new AccountTransferService(
                container.get(TransferLoggerService.class),
                container.get(CurrencyConverterService.class),
                container.get(TransactionFactory.class)));

        container.register(InterestCalculatorService.class, new InterestCalculatorService());
        container.register(InterestService.class, new InterestService(
                container.get(IBankAccountService.class),
                container.get(InterestCalculatorService.class),
                container.get(DepositTransferService.class),
                container.get(MoneyFormatter.class)));
        container.register(InterestScheduler.class, new InterestScheduler(
                container.get(InterestService.class)));

        container.register(Gson.class, new Gson());
        container.register(BankAccountSerializeFactory.class, new BankAccountSerializeFactory());

        container.register(BankAccountJsonSerializer.class, new BankAccountJsonSerializer(
                container.get(BankAccountSerializeFactory.class)));
        container.register(BankAccountXmlSerializer.class, new BankAccountXmlSerializer(
                container.get(BankAccountSerializeFactory.class)));
        container.register(BankAccountGsonSerializer.class, new BankAccountGsonSerializer(
                container.get(Gson.class),
                container.get(BankAccountSerializeFactory.class)));

        return container;
    }
}
