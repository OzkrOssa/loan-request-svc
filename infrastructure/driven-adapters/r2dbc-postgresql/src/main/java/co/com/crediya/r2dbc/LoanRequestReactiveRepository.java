package co.com.crediya.r2dbc;

import co.com.crediya.model.loanrequest.LoanRequest;
import co.com.crediya.r2dbc.entities.LoanRequestEntity;
import org.springframework.data.repository.query.ReactiveQueryByExampleExecutor;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface LoanRequestReactiveRepository extends ReactiveCrudRepository<LoanRequestEntity, Long>, ReactiveQueryByExampleExecutor<LoanRequestEntity> {
    Mono<LoanRequest> findByEmail(String email);
}
