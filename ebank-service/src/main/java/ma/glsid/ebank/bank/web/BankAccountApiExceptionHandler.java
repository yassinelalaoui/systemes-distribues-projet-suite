package ma.glsid.ebank.bank.web;

import ma.glsid.ebank.bank.client.CustomerServiceUnavailableException;
import ma.glsid.ebank.bank.service.BankAccountNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class BankAccountApiExceptionHandler {
    @ExceptionHandler(BankAccountNotFoundException.class)
    ProblemDetail accountNotFound(BankAccountNotFoundException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(CustomerServiceUnavailableException.class)
    ProblemDetail customerServiceUnavailable(CustomerServiceUnavailableException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, exception.getMessage());
    }
}
