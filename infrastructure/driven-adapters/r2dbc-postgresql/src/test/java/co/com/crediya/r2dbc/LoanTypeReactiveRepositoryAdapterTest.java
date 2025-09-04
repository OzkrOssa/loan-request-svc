package co.com.crediya.r2dbc;

import co.com.crediya.r2dbc.entities.LoanTypeEntity;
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
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoanTypeReactiveRepositoryAdapterTest {
    @Mock
    LoanTypeReactiveRepository repository;

    @Mock
    ObjectMapper mapper;

    @Mock
    private TransactionalOperator txOperator;

    @InjectMocks
    LoanTypeReactiveRepositoryAdapter adapter;

    private LoanTypeEntity loanTypeEntity;


    @Test
    void testExistsById_Success() {
        when(repository.existsById(anyLong())).thenReturn(Mono.just(true));
        when(txOperator.transactional(any(Mono.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        StepVerifier.create(adapter.existsById(anyLong()))
                .expectNextMatches(b -> b.equals(true))
                .verifyComplete();
    }

    @Test
    void testExistsById_FailWithInvalidId() {
        when(repository.existsById(anyLong())).thenReturn(Mono.just(false));
        when(txOperator.transactional(any(Mono.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        StepVerifier.create(adapter.existsById(anyLong()))
                .expectNextMatches(b -> b.equals(false))
                .verifyComplete();
    }
}
