package co.com.crediya.usecase.getloanrequest.exception;

public class LoanRequestNotFoundByIdException extends RuntimeException {
    public LoanRequestNotFoundByIdException(String message) {
        super(message);
    }
}
