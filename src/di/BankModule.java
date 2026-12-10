package di;

import accounts.serialization.BankAccountJsonSerializer;
import accounts.serialization.BankAccountSerializer;
import accounts.services.BankAccountService;
import accounts.services.IBankAccountService;
import com.google.gson.Gson;
import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import currency.Currency;
import notifier.EmailNotifierService;
import notifier.NotifierService;

public class BankModule extends AbstractModule {

    public static final String BANK_CODE = "2010";

    public static final Currency DISPLAY_CURRENCY = Currency.EUR;

    @Override
    protected void configure() {
        bind(NotifierService.class).to(EmailNotifierService.class);
        bind(IBankAccountService.class).to(BankAccountService.class);
        bind(BankAccountSerializer.class).to(BankAccountJsonSerializer.class);

        bind(Gson.class).toInstance(new Gson());

        bindConstant().annotatedWith(Names.named("bankCode")).to(BANK_CODE);
        bindConstant().annotatedWith(Names.named("displayCurrency")).to(DISPLAY_CURRENCY);
    }
}
