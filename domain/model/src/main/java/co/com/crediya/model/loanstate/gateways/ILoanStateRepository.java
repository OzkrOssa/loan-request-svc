package co.com.crediya.model.loanstate.gateways;

import co.com.crediya.model.loanstate.LoanState;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ILoanStateRepository {
    Mono<LoanState> save(LoanState loanState);
    Mono<LoanState> findById(Long id);
    Flux<LoanState> findAll();
    Mono<Boolean> existsById(Long id);
}
