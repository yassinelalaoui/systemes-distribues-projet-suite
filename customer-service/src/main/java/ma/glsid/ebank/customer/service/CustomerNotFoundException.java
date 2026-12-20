package ma.glsid.ebank.customer.service;

public class CustomerNotFoundException extends RuntimeException {
    public CustomerNotFoundException(Long id) {
        super("Customer " + id + " was not found");
    }
}
