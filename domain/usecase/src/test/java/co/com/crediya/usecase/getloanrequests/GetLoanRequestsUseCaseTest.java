package co.com.crediya.usecase.getloanrequests;

import co.com.crediya.model.loanrequest.LoanRequest;
import co.com.crediya.model.loanrequest.gateways.ILoanRequestRepository;
import co.com.crediya.model.user.User;
import co.com.crediya.model.userserviceclient.IUserServiceClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetLoanRequestsUseCaseTest {

    @Mock
    private ILoanRequestRepository repo;

    @Mock
    private IUserServiceClient userServiceGateway;

    @InjectMocks
    private GetLoanRequestsUseCase useCase;

    private LoanRequest loanRequest;
    private User user;

    @BeforeEach
    void setUp() {
        loanRequest = LoanRequest.builder()
                .id(1L)
                .email("test@test.com")
                .loanTypeId(1L)
                .amount(1000L)
                .term(12)
                .build();

        user = User.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .document("DOC123")
                .baseSalary(1000L)
                .build();
    }

    @Test
    void test_GetLoanRequests_SuccessWithUserEnrichment() {
        // Mock del repo
        when(repo.countByLoanStateId(anyLong())).thenReturn(Mono.just(1L));
        when(repo.findByLoanStateId(anyLong(), anyInt(), anyInt()))
                .thenReturn(Flux.just(loanRequest));

        // Mock del userService
        when(userServiceGateway.getUserByEmail(anyString())).thenReturn(Mono.just(user));

        StepVerifier.create(useCase.execute(0, 10, 1L))
                .expectNextMatches(pageResult -> {
                    LoanRequest lr = pageResult.getContent().get(0);
                    return lr.getEmail().equals("test@test.com") &&
                            lr.getUser() != null &&
                            lr.getUser().getFirstName().equals("John");
                })
                .verifyComplete();
    }

    @Test
    void test_GetLoanRequests_EmptyResult() {
        when(repo.countByLoanStateId(anyLong())).thenReturn(Mono.just(0L));
        when(repo.findByLoanStateId(anyLong(), anyInt(), anyInt()))
                .thenReturn(Flux.empty());

        StepVerifier.create(useCase.execute(0, 10, 1L))
                .expectNextMatches(pageResult -> pageResult.getContent().isEmpty())
                .verifyComplete();
    }
}
