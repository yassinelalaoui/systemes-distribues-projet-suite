package ma.glsid.ebank.customer.repository;

import ma.glsid.ebank.customer.domain.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> { }
