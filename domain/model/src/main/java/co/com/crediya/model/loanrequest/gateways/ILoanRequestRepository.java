package co.com.crediya.model.loanrequest.gateways;

import co.com.crediya.model.loanrequest.LoanRequest;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ILoanRequestRepository {
    Mono<LoanRequest> save(LoanRequest loanRequest);
    Mono<LoanRequest> findByEmail(String email);
    Mono<LoanRequest> findById(Long id);
    Flux<LoanRequest> findAll();
}
