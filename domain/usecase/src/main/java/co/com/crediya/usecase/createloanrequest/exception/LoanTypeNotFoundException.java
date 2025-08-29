package co.com.crediya.usecase.createloanrequest.exception;

public class LoanTypeNotFoundException extends RuntimeException{
    public LoanTypeNotFoundException(String message) {
        super(message);
    }
}
