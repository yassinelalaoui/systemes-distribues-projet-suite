package ma.glsid.ebank.bank.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
public class BankAccount {
    @Id
    private String id;
    private BigDecimal balance;
    @Enumerated(EnumType.STRING)
    private AccountType type;
    private String currency;
    private Long customerId;
    private Instant createdAt;

    protected BankAccount() { }

    public BankAccount(String id, BigDecimal balance, AccountType type, String currency, Long customerId,
                       Instant createdAt) {
        this.id = id;
        this.balance = balance;
        this.type = type;
        this.currency = currency;
        this.customerId = customerId;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public BigDecimal getBalance() { return balance; }
    public AccountType getType() { return type; }
    public String getCurrency() { return currency; }
    public Long getCustomerId() { return customerId; }
    public Instant getCreatedAt() { return createdAt; }
    public void setId(String id) { this.id = id; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
    public void setType(AccountType type) { this.type = type; }
    public void setCurrency(String currency) { this.currency = currency; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
