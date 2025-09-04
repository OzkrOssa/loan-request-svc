package co.com.crediya.usecase.getloanrequests;

import co.com.crediya.model.loanrequest.LoanRequest;
import co.com.crediya.model.loanrequest.gateways.ILoanRequestRepository;
import co.com.crediya.usecase.getloanrequest.GetLoanRequestUseCase;
import co.com.crediya.usecase.getloanrequest.exception.LoanRequestNotFoundByEmailException;
import co.com.crediya.usecase.getloanrequest.exception.LoanRequestNotFoundByIdException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetLoanRequestsUseCaseTest {
    @Mock
    private ILoanRequestRepository repo;

    @InjectMocks
    private GetLoanRequestsUseCase useCase;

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
    void test_GetLoanRequests_SuccessWithEmailEmpty() {
        when(repo.findAll()).thenReturn(Flux.just(loanRequest));

        StepVerifier.create(useCase.execute(null))
                .expectNext(loanRequest)
                .verifyComplete();
    }

    @Test
    void test_GetLoanRequests_SuccessWithValidEmail() {
        when(repo.findByEmail("test@test.com")).thenReturn(Mono.just(loanRequest));

        StepVerifier.create(useCase.execute("test@test.com"))
                .expectNext(loanRequest)
                .verifyComplete();
    }
}
