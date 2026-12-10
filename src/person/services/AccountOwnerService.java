package person.services;

import com.google.inject.Singleton;

import com.google.inject.Inject;
import person.AccountOwner;
import person.factories.AccountOwnerFactory;

import java.util.LinkedList;
import java.util.List;

@Singleton
public class AccountOwnerService {

    private final AccountOwnerFactory accountOwnerFactory;

    private final List<AccountOwner> accountOwners = new LinkedList<>();

    @Inject
    public AccountOwnerService(AccountOwnerFactory accountOwnerFactory) {
        this.accountOwnerFactory = accountOwnerFactory;
    }

    public AccountOwner createAccountOwner(String name, String lastName) {
        AccountOwner owner = accountOwnerFactory.createAccountOwner(name, lastName);

        accountOwners.add(owner);

        return owner;
    }

    public List<AccountOwner> getAccountOwners() {
        return accountOwners;
    }
}