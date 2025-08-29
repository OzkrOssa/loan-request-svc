package co.com.crediya.usecase.createloanrequest;

import co.com.crediya.model.loanrequest.LoanRequest;
import reactor.core.publisher.Mono;

public interface ICreateLoanRequestUseCase {
    Mono<LoanRequest> execute(LoanRequest loanRequest);
}
