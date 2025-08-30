package co.com.crediya.usecase.getloanrequests;

import co.com.crediya.model.loanrequest.LoanRequest;
import reactor.core.publisher.Flux;

public interface IGetLoanRequestsUseCase {
   Flux<LoanRequest> execute(String email);
}
