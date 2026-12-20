package ma.glsid.ebank.customer.service;

import ma.glsid.ebank.customer.domain.Customer;
import ma.glsid.ebank.customer.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;

import java.util.List;

@Service
public class CustomerService {
    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    @McpTool(name = "get_all_customers", description = "Retourne la liste de tous les clients enregistrés.")
    public List<Customer> findAll() { return repository.findAll(); }

    @McpTool(name = "get_customer_by_id", description = "Recherche un client à partir de son identifiant.")
    public Customer findById(@McpToolParam(description = "Identifiant du client", required = true) Long id) {
        return repository.findById(id).orElseThrow(() -> new CustomerNotFoundException(id));
    }

    @McpTool(name = "create_customer", description = "Crée un client avec son nom et son adresse e-mail.")
    public Customer save(@McpToolParam(description = "Nom et adresse e-mail du nouveau client", required = true) Customer customer) {
        customer.setId(null);
        return repository.save(customer);
    }
}
