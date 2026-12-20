package ma.glsid.ebank.bank.web;

import ma.glsid.ebank.bank.client.CustomerRestClient;
import ma.glsid.ebank.bank.domain.BankAccount;
import ma.glsid.ebank.bank.service.BankAccountService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/accounts")
public class BankAccountController {
    private final BankAccountService accounts;
    private final CustomerRestClient customers;

    public BankAccountController(BankAccountService accounts, CustomerRestClient customers) {
        this.accounts = accounts;
        this.customers = customers;
    }

    @GetMapping
    public List<BankAccount> findAll() { return accounts.findAll(); }

    @GetMapping("/{id}")
    public BankAccountView findById(@PathVariable("id") String id) {
        BankAccount account = accounts.findById(id);
        return BankAccountView.from(account, customers.findCustomerById(account.getCustomerId()));
    }

    @GetMapping("/customer/{customerId}")
    public List<BankAccount> findByCustomer(@PathVariable("customerId") Long customerId) {
        return accounts.findByCustomerId(customerId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BankAccount save(@RequestBody BankAccount account) { return accounts.save(account); }
}
