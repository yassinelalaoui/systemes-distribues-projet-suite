package ma.glsid.ebank.bank.service;

public class BankAccountNotFoundException extends RuntimeException {
    public BankAccountNotFoundException(String id) {
        super("Bank account " + id + " was not found");
    }
}
