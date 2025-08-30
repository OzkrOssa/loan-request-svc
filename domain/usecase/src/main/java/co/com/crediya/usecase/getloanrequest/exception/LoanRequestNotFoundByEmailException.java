package co.com.crediya.usecase.getloanrequest.exception;

public class LoanRequestNotFoundByEmailException extends RuntimeException {
    public LoanRequestNotFoundByEmailException(String message) {
        super(message);
    }
}
