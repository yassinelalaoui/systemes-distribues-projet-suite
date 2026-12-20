package ma.glsid.ebank.bank.web;

import ma.glsid.ebank.bank.client.Customer;
import ma.glsid.ebank.bank.domain.AccountType;
import ma.glsid.ebank.bank.domain.BankAccount;

import java.math.BigDecimal;
import java.time.Instant;

public record BankAccountView(String id, BigDecimal balance, AccountType type, String currency,
                              Instant createdAt,
                              Long customerId, Customer customer) {
    public static BankAccountView from(BankAccount account, Customer customer) {
        return new BankAccountView(account.getId(), account.getBalance(), account.getType(),
                account.getCurrency(), account.getCreatedAt(), account.getCustomerId(), customer);
    }
}
