package ma.glsid.ebank.bank.client;

import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Component
public class CustomerRestClientFallbackFactory implements FallbackFactory<CustomerRestClient> {
    @Override
    public CustomerRestClient create(Throwable cause) {
        return id -> { throw new CustomerServiceUnavailableException(cause); };
    }
}
