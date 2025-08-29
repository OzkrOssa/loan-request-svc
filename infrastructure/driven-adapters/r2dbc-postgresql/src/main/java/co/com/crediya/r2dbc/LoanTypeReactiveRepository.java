package co.com.crediya.r2dbc;

import co.com.crediya.model.loanrequest.LoanRequest;
import co.com.crediya.r2dbc.entities.LoanRequestEntity;
import co.com.crediya.r2dbc.entities.LoanTypeEntity;
import org.springframework.data.repository.query.ReactiveQueryByExampleExecutor;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface LoanTypeReactiveRepository extends ReactiveCrudRepository<LoanTypeEntity, Long>, ReactiveQueryByExampleExecutor<LoanTypeEntity> {
    Mono<Boolean> existsById(Long id);
}
