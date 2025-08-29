package co.com.crediya.r2dbc;

import co.com.crediya.model.loanrequest.LoanRequest;
import co.com.crediya.model.loanrequest.gateways.ILoanRequestRepository;
import co.com.crediya.model.loantype.LoanType;
import co.com.crediya.model.loantype.gateways.ILoanTypeRepository;
import co.com.crediya.r2dbc.entities.LoanRequestEntity;
import co.com.crediya.r2dbc.entities.LoanTypeEntity;
import co.com.crediya.r2dbc.helper.ReactiveAdapterOperations;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Mono;

@Repository
public class LoanTypeReactiveRepositoryAdapter extends ReactiveAdapterOperations<
        LoanType,
        LoanTypeEntity,
    Long,
        LoanTypeReactiveRepository
> implements ILoanTypeRepository {
    private final TransactionalOperator txOperator;
    public LoanTypeReactiveRepositoryAdapter(LoanTypeReactiveRepository repository, ObjectMapper mapper, TransactionalOperator txOperator) {
        super(repository, mapper, d -> mapper.map(d, LoanType.LoanTypeBuilder.class).build(),txOperator);
        this.txOperator = txOperator;
    }

    @Override
    public Mono<Boolean> existsById(Long id) {
        return repository.existsById(id)
                .as(txOperator::transactional);
    }
}
