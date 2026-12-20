package ma.glsid.ebank.customer;

import ma.glsid.ebank.customer.domain.Customer;
import ma.glsid.ebank.customer.repository.CustomerRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class CustomerServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(CustomerServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner seedCustomers(CustomerRepository customers) {
        return args -> {
            if (customers.count() == 0) {
                customers.save(new Customer(null, "Mohammed", "mohammed@gmail.com"));
                customers.save(new Customer(null, "Iman", "iman@gmail.com"));
                customers.save(new Customer(null, "Yassin", "yassin@gmail.com"));
            }
        };
    }
}
