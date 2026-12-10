package accounts.serialization;

import com.google.inject.Inject;
import com.google.inject.Singleton;

import accounts.BankAccount;

import java.util.List;

@Singleton
public class BankAccountXmlSerializer implements BankAccountSerializer {

    private final BankAccountSerializeFactory bankAccountSerializeFactory;

    @Inject
    public BankAccountXmlSerializer(BankAccountSerializeFactory bankAccountSerializeFactory) {
        this.bankAccountSerializeFactory = bankAccountSerializeFactory;
    }

    public String serializeAll(List<BankAccount> bankAccounts) {
        StringBuilder builder = new StringBuilder();

        builder.append("<root>");
        for (BankAccount bankAccount : bankAccounts) {
            builder.append(this.serialize(bankAccount));
        }
        builder.append("</root>");

        return builder.toString();
    }

    public String serialize(BankAccount bankAccount) {
        BankAccountSerialize bankAccountSerialize =
                bankAccountSerializeFactory.createBankAccountSerialize(bankAccount);

        StringBuilder builder = new StringBuilder();

        builder.append("<bankAccount>");
        builder.append("<bankAccountNumber>");
        builder.append(bankAccountSerialize.accountNumber);
        builder.append("</bankAccountNumber>");
        builder.append("<currency>");
        builder.append(bankAccountSerialize.currency);
        builder.append("</currency>");
        builder.append("</bankAccount>");

        return builder.toString();
    }
}
