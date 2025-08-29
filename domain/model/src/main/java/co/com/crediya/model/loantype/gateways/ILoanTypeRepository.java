package co.com.crediya.model.loantype.gateways;

import co.com.crediya.model.loanstate.LoanState;
import co.com.crediya.model.loantype.LoanType;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ILoanTypeRepository {
    Mono<LoanType> save(LoanType loanState);
    Mono<LoanType> findById(Long id);
    Flux<LoanType> findAll();
    Mono<Boolean> existsById(Long id);
}
