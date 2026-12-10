package currency;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;

import java.util.Locale;

@Singleton
public class MoneyFormatter {

    private final CurrencyConverterService converter;
    private final Currency displayCurrency;

    @Inject
    public MoneyFormatter(CurrencyConverterService converter, @Named("displayCurrency") Currency displayCurrency) {
        this.converter = converter;
        this.displayCurrency = displayCurrency;
    }

    public String format(double amount, Currency currency) {
        String original = plain(amount, currency);

        if (currency == displayCurrency) {
            return original;
        }

        double converted = converter.convert(amount, currency, displayCurrency);

        return original + " (≈ " + plain(converted, displayCurrency) + ")";
    }

    private String plain(double amount, Currency currency) {
        return String.format(Locale.ROOT, "%.2f %s", amount, currency);
    }
}
