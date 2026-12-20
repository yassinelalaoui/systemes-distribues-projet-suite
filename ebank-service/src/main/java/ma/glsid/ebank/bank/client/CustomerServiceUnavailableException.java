package ma.glsid.ebank.bank.client;

public class CustomerServiceUnavailableException extends RuntimeException {
    public CustomerServiceUnavailableException(Throwable cause) {
        super("Customer Service is temporarily unavailable", cause);
    }
}
