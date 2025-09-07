package co.com.crediya.usecase.getloanrequests;

import co.com.crediya.model.loanrequest.LoanRequest;
import co.com.crediya.model.pageresult.PageResult;
import reactor.core.publisher.Mono;

public interface IGetLoanRequestsUseCase {
    Mono<PageResult<LoanRequest>> execute(int page, int size, Long loanStateId);
}
