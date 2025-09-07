package co.com.crediya.r2dbc;

import co.com.crediya.r2dbc.entities.LoanRequestEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.ReactiveQueryByExampleExecutor;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface LoanRequestReactiveRepository extends ReactiveCrudRepository<LoanRequestEntity, Long>, ReactiveQueryByExampleExecutor<LoanRequestEntity> {
    Mono<LoanRequestEntity> findByEmail(String email);

    @Query("SELECT * FROM loan_requests WHERE loan_state_id = :loanStateId ORDER BY id LIMIT :limit OFFSET :offset")
    Flux<LoanRequestEntity> findByLoanStateId(Long loanStateId, int limit, long offset);

    Mono<Long> countByLoanStateId(Long loanStateId);
}
