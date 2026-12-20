package ma.glsid.ebank.bank;

import ma.glsid.ebank.bank.domain.BankAccount;
import ma.glsid.ebank.bank.domain.AccountType;
import ma.glsid.ebank.bank.repository.BankAccountRepository;
import ma.glsid.ebank.bank.service.BankAccountService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;

@SpringBootApplication
@EnableFeignClients
public class EbankServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(EbankServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner seedAccounts(BankAccountRepository accounts, BankAccountService accountService) {
        return args -> {
            if (accounts.count() == 0) {
                for (long customerId = 1; customerId <= 3; customerId++) {
                    for (int index = 1; index <= 5; index++) {
                        accountService.saveSeed(new BankAccount(null,
                                BigDecimal.valueOf(1000 + customerId * 100 + index * 25),
                                index % 2 == 0 ? AccountType.SAVINGS : AccountType.CURRENT,
                                "MAD", customerId, null));
                    }
                }
            }
        };
    }
}
