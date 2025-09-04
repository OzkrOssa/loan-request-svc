package co.com.crediya.usecase.getloanrequest;

import co.com.crediya.model.loanrequest.LoanRequest;
import co.com.crediya.model.loanrequest.gateways.ILoanRequestRepository;
import co.com.crediya.usecase.getloanrequest.exception.LoanRequestNotFoundByIdException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetLoanRequestUseCaseTest {
    @Mock
    private ILoanRequestRepository repo;

    @InjectMocks
    private GetLoanRequestUseCase useCase;

    private LoanRequest loanRequest;

    @BeforeEach
    void setUp() {
        loanRequest = LoanRequest.builder()
                .id(1L)
                .loanTypeId(1L)
                .amount(1000L)
                .term(12)
                .build();
    }

    @Test
    void test_GetLoanRequestById_Success() {
        when(repo.findById(anyLong())).thenReturn(Mono.just(loanRequest));

        StepVerifier.create(useCase.execute(anyLong()))
                .expectNext(loanRequest)
                .verifyComplete();
    }

    @Test
    void test_GetLoanRequestById_FailWithInvalidId() {
        when(repo.findById(anyLong())).thenReturn(Mono.error(new LoanRequestNotFoundByIdException("Loan request not found")));

        StepVerifier.create(useCase.execute(anyLong()))
                .expectError(LoanRequestNotFoundByIdException.class)
                .verify();
    }
}
