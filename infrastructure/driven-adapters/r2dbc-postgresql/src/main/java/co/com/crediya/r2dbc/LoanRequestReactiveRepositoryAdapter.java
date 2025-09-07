package co.com.crediya.r2dbc;

import co.com.crediya.model.loanrequest.LoanRequest;
import co.com.crediya.model.loanrequest.gateways.ILoanRequestRepository;
import co.com.crediya.r2dbc.entities.LoanRequestEntity;
import co.com.crediya.r2dbc.helper.ReactiveAdapterOperations;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public class LoanRequestReactiveRepositoryAdapter extends ReactiveAdapterOperations<
        LoanRequest,
        LoanRequestEntity,
        Long,
        LoanRequestReactiveRepository
        > implements ILoanRequestRepository {
    private final TransactionalOperator txOperator;

    public LoanRequestReactiveRepositoryAdapter(LoanRequestReactiveRepository repository, ObjectMapper mapper, TransactionalOperator txOperator) {
        super(repository, mapper, d ->
                LoanRequest.builder()
                        .id(d.getId())
                        .email(d.getEmail())
                        .amount(d.getAmount())
                        .term(d.getTerm())
                        .loanTypeId(d.getLoanTypeId())
                        .loanStateId(d.getLoanStateId())
                        .build(), txOperator);
        this.txOperator = txOperator;
    }

    @Override
    public Mono<LoanRequest> findByEmail(String email) {
        return repository.findByEmail(email)
                .map(entity -> mapper.map(entity, LoanRequest.class))
                .as(txOperator::transactional);
    }

    @Override
    public Flux<LoanRequest> findByLoanStateId(Long loanStateId, int page, int size) {
        long offset = (long) (page - 1) * size;
        return repository.findByLoanStateId(loanStateId, size, offset)
                .map(entity -> mapper.map(entity, LoanRequest.class));
    }

    @Override
    public Mono<Long> countByLoanStateId(Long loanStateId) {
        return repository.countByLoanStateId(loanStateId);
    }
}
