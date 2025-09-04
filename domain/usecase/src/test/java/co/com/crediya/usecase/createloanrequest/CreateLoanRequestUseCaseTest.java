package co.com.crediya.usecase.createloanrequest;

import co.com.crediya.model.loanrequest.LoanRequest;
import co.com.crediya.model.loanrequest.gateways.ILoanRequestRepository;
import co.com.crediya.model.loantype.gateways.ILoanTypeRepository;
import co.com.crediya.usecase.createloanrequest.exception.LoanTypeNotFoundException;
import co.com.crediya.usecase.getloanrequest.exception.LoanRequestNotFoundByIdException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateLoanRequestUseCaseTest {

    @Mock
    private ILoanRequestRepository loanRequestRepo;

    @Mock
    ILoanTypeRepository loanTypeRepo;

    @InjectMocks
    private CreateLoanRequestUseCase useCase;

    private LoanRequest loanRequest;
            ;

    @BeforeEach
    void setUp() {
       loanRequest = LoanRequest.builder()
               .loanTypeId(1L)
               .amount(1000L)
               .term(12)
               .build();
    }

    @Test
    void test_CreateLoanRequest_Success() {
       when(loanTypeRepo.existsById(any(Long.class))).thenReturn(Mono.just(true));
       when(loanRequestRepo.save(any(LoanRequest.class))).thenReturn(Mono.just(loanRequest));

        StepVerifier.create(useCase.execute(loanRequest))
                .expectNext(loanRequest)
                .verifyComplete();
    }

    @Test
    void test_CreateLoanRequest_FailWithInvalidLoanTypeId() {
        when(loanTypeRepo.existsById(any(Long.class))).thenReturn(Mono.just(false));

        StepVerifier.create(useCase.execute(loanRequest))
                .expectError(LoanTypeNotFoundException.class)
                .verify();

        verify(loanRequestRepo, never()).save(any(LoanRequest.class));
    }

}
