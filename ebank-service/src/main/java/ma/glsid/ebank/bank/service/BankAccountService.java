package ma.glsid.ebank.bank.service;

import ma.glsid.ebank.bank.client.Customer;
import ma.glsid.ebank.bank.client.CustomerRestClient;
import ma.glsid.ebank.bank.domain.BankAccount;
import ma.glsid.ebank.bank.repository.BankAccountRepository;
import org.springframework.stereotype.Service;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;

import java.util.List;
import java.time.Instant;
import java.util.UUID;

@Service
public class BankAccountService {
    private final BankAccountRepository repository;
    private final CustomerRestClient customers;

    public BankAccountService(BankAccountRepository repository, CustomerRestClient customers) {
        this.repository = repository;
        this.customers = customers;
    }

    @McpTool(name = "get_all_bank_accounts", description = "Retourne tous les comptes bancaires.")
    public List<BankAccount> findAll() { return repository.findAll(); }

    @McpTool(name = "get_bank_account_by_id", description = "Recherche un compte bancaire par son identifiant.")
    public BankAccount findById(@McpToolParam(description = "Identifiant du compte", required = true) String id) {
        return repository.findById(id).orElseThrow(() -> new BankAccountNotFoundException(id));
    }

    @McpTool(name = "get_accounts_for_customer", description = "Retourne les comptes d'un client après vérification de son existence.")
    public List<BankAccount> findByCustomerId(@McpToolParam(description = "Identifiant du client", required = true) Long customerId) {
        customers.findCustomerById(customerId);
        return repository.findByCustomerId(customerId);
    }

    @McpTool(name = "create_bank_account", description = "Crée un compte bancaire pour un client existant.")
    public BankAccount save(@McpToolParam(description = "Informations du compte à créer", required = true) BankAccount account) {
        customers.findCustomerById(account.getCustomerId());
        return persist(account);
    }

    public BankAccount saveSeed(BankAccount account) {
        return persist(account);
    }

    private BankAccount persist(BankAccount account) {
        account.setId(UUID.randomUUID().toString());
        account.setCreatedAt(Instant.now());
        return repository.save(account);
    }
}
