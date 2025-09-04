package co.com.crediya.r2dbc;

import co.com.crediya.r2dbc.entities.LoanRequestEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoanRequestReactiveRepositoryAdapterTest {
    @Mock
    LoanRequestReactiveRepository repository;

    @Mock
    ObjectMapper mapper;

    @Mock
    private TransactionalOperator txOperator;

    @InjectMocks
    LoanRequestReactiveRepositoryAdapter adapter;

    private LoanRequestEntity loanRequestEntity;

    @BeforeEach
    void setUp() {
        loanRequestEntity = new LoanRequestEntity();
        loanRequestEntity.setId(1L);
        loanRequestEntity.setEmail("test@test.com");
        loanRequestEntity.setAmount(1000L);
        loanRequestEntity.setTerm(12);
        loanRequestEntity.setLoanTypeId(1L);
        loanRequestEntity.setLoanStateId(1L);
    }

    @Test
    void testFindByEmail_Success() {
        when(repository.findByEmail(any(String.class)))
                .thenReturn(Mono.just(loanRequestEntity));
        when(txOperator.transactional(any(Mono.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        StepVerifier.create(adapter.findByEmail("test@test.com)"))
                .expectNextMatches(
                        loanRequest -> loanRequest.getEmail().equals("test@test.com")
                )
                .expectComplete();
    }

    @Test
    void testFindByEmail_FailWithInvalidEmail() {
        when(repository.findByEmail(any(String.class)))
                .thenReturn(Mono.empty());
        when(txOperator.transactional(any(Mono.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        StepVerifier.create(adapter.findByEmail("test@test.com)"))
                .expectNext()
                .expectComplete();
    }
}
