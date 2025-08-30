package co.com.crediya.usecase.getloanrequest;

import co.com.crediya.model.loanrequest.LoanRequest;
import reactor.core.publisher.Mono;

public interface IGetLoanRequestUseCase {
   Mono<LoanRequest>execute(Long id);
}
