package co.com.crediya.api;

import co.com.crediya.api.config.WebPropertiesConfig;
import co.com.crediya.api.dtos.LoanRequestDTO;
import co.com.crediya.api.dtos.ResponseDTO;
import co.com.crediya.api.exception.GlobalExceptionHandler;
import co.com.crediya.config.SecurityConfig;
import co.com.crediya.model.loanrequest.LoanRequest;
import co.com.crediya.model.tokenprovider.TokenProvider;
import co.com.crediya.usecase.createloanrequest.ICreateLoanRequestUseCase;
import co.com.crediya.usecase.getloanrequest.IGetLoanRequestUseCase;
import co.com.crediya.usecase.getloanrequest.exception.LoanRequestNotFoundByEmailException;
import co.com.crediya.usecase.getloanrequest.exception.LoanRequestNotFoundByIdException;
import co.com.crediya.usecase.getloanrequests.IGetLoanRequestsUseCase;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.validation.BindingResult;
import org.springframework.validation.Validator;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;


@ContextConfiguration(classes = {RouterRest.class, Handler.class})
@Import({GlobalExceptionHandler.class, WebPropertiesConfig.class,  SecurityConfig.class})
@WebFluxTest
class RouterRestTest {
    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private ICreateLoanRequestUseCase createLoanRequestUseCase;
    @MockitoBean
    private IGetLoanRequestUseCase getLoanRequestUseCase;
    @MockitoBean
    private IGetLoanRequestsUseCase getLoanRequestsUseCase;
    @MockitoBean
    private TokenProvider tokenProvider;
    @MockitoBean
    private Validator validator;

    private LoanRequestDTO validLoanRequestDTO;

    @BeforeEach
    void setUp() {
        validLoanRequestDTO = new LoanRequestDTO();
        validLoanRequestDTO.setAmount(5000L);
        validLoanRequestDTO.setTerm(12);
        validLoanRequestDTO.setLoanTypeId(1L);
        validLoanRequestDTO.setEmail("test@test.com");
        validLoanRequestDTO.setLoanTypeId(1L);
    }

    @Test
    void health_OK() {
        webTestClient.get()
                .uri("/api/v1/health")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectBody(new ParameterizedTypeReference<Map<String, Object>>() {
                })
                .value(response -> {
                    Assertions.assertThat(response)
                            .containsEntry("server_status", "OK")
                            .containsEntry("service", "AuthService");
                    Assertions.assertThat(response.get("timestamp")).isNotNull();
                });
    }

    @Test
    void createLoanRequest_OK() {
        LoanRequest lr = LoanRequest.builder()
                .id(1L)
                .amount(validLoanRequestDTO.getAmount())
                .term(validLoanRequestDTO.getTerm())
                .email(validLoanRequestDTO.getEmail())
                .loanTypeId(validLoanRequestDTO.getLoanTypeId())
                .build();
        when(tokenProvider.validateToken(anyString())).thenReturn(true);
        when(tokenProvider.getEmailFromToken(anyString())).thenReturn("test@test.com");
        when(tokenProvider.getRoleFromToken(anyString())).thenReturn("USER");
        doAnswer(invocation -> {
            invocation.getArgument(1);
            return null;
        }).when(validator).validate(any(LoanRequestDTO.class), any(BindingResult.class));

        when(createLoanRequestUseCase.execute(any(LoanRequest.class))).thenReturn(Mono.just(lr));

        webTestClient.post()
                .uri("/api/v1/loan-request")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.AUTHORIZATION, "Bearer faketoken123")
                .bodyValue(validLoanRequestDTO)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.message").isEqualTo("Loan request created successfully")
                .jsonPath("$.errors").isEmpty();
    }

    @Test
    void createLoanRequest_BadRequest() {
        validLoanRequestDTO.setAmount(-5000L);

        when(tokenProvider.validateToken(anyString())).thenReturn(true);
        when(tokenProvider.getEmailFromToken(anyString())).thenReturn("test@crediya.com");
        when(tokenProvider.getRoleFromToken(anyString())).thenReturn("USER");
        doAnswer(invocation -> {
            BindingResult errors = invocation.getArgument(1);
            errors.rejectValue("amount", "amount", "The amount must be a positive number");
            return null;
        }).when(validator).validate(any(LoanRequestDTO.class), any(BindingResult.class));

        webTestClient.post()
                .uri("/api/v1/loan-request")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.AUTHORIZATION, "Bearer faketoken123")
                .bodyValue(validLoanRequestDTO)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody(ResponseDTO.class)
                .value(response -> {
                    Assertions.assertThat(response.isSuccess()).isFalse();
                    Assertions.assertThat(response.getMessage()).isEqualTo("Validation error");
                    Assertions.assertThat(response.getErrors()).isNotNull();
                });
    }

    @Test
    void getLoanRequestById_OK() {
        Long loanRequestId = 1L;
        LoanRequest lr = LoanRequest.builder()
                .id(loanRequestId)
                .amount(validLoanRequestDTO.getAmount())
                .term(validLoanRequestDTO.getTerm())
                .email(validLoanRequestDTO.getEmail())
                .loanTypeId(validLoanRequestDTO.getLoanTypeId())
                .build();
        when(tokenProvider.validateToken(anyString())).thenReturn(true);
        when(tokenProvider.getEmailFromToken(anyString())).thenReturn("test@crediya.com");
        when(tokenProvider.getRoleFromToken(anyString())).thenReturn("ADVISOR");
        when(getLoanRequestUseCase.execute(anyLong())).thenReturn(Mono.just(lr));

        webTestClient.get()
                .uri("/api/v1/loan-request/{id}", loanRequestId)
                .accept(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.AUTHORIZATION, "Bearer faketoken123")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.message").isEqualTo("Loan request retrieved successfully")
                .jsonPath("$.errors").isEmpty()
                .jsonPath("$.data.id").isEqualTo(loanRequestId)
                .jsonPath("$.data.amount").isEqualTo(validLoanRequestDTO.getAmount())
                .jsonPath("$.data.term").isEqualTo(validLoanRequestDTO.getTerm())
                .jsonPath("$.data.email").isEqualTo(validLoanRequestDTO.getEmail())
                .jsonPath("$.data.loanTypeId").isEqualTo(validLoanRequestDTO.getLoanTypeId());
    }

    @Test
    void getLoanRequestById_NotFound() {
        Long loanRequestId = 1L;

        when(tokenProvider.validateToken(anyString())).thenReturn(true);
        when(tokenProvider.getEmailFromToken(anyString())).thenReturn("test@crediya.com");
        when(tokenProvider.getRoleFromToken(anyString())).thenReturn("ADVISOR");
        when(getLoanRequestUseCase.execute(anyLong()))
                .thenReturn(
                        Mono.error(
                                new LoanRequestNotFoundByIdException("Loan request not found with id: " + loanRequestId)
                        )
                );

        webTestClient.get()
                .uri("/api/v1/loan-request/{id}", loanRequestId)
                .accept(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.AUTHORIZATION, "Bearer faketoken123")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.success").isEqualTo(false)
                .jsonPath("$.message").isEqualTo("Not Found")
                .jsonPath("$.errors").isArray();
    }

    @Test
    void getLoanRequests_OK_With_Out_Email() {
        Long loanRequestId = 1L;
        LoanRequest lr = LoanRequest.builder()
                .id(loanRequestId)
                .amount(validLoanRequestDTO.getAmount())
                .term(validLoanRequestDTO.getTerm())
                .email(validLoanRequestDTO.getEmail())
                .loanTypeId(validLoanRequestDTO.getLoanTypeId())
                .build();
        when(tokenProvider.validateToken(anyString())).thenReturn(true);
        when(tokenProvider.getEmailFromToken(anyString())).thenReturn("test@crediya.com");
        when(tokenProvider.getRoleFromToken(anyString())).thenReturn("ADVISOR");
        when(getLoanRequestsUseCase.execute(null)).thenReturn(Flux.just(lr));
        webTestClient.get()
                .uri("/api/v1/loan-request")
                .accept(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.AUTHORIZATION, "Bearer faketoken123")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.message").isEqualTo("Loan requests retrieved successfully")
                .jsonPath("$.errors").isEmpty();
    }

    @Test
    void getLoanRequests_OK_With_Email() {
        Long loanRequestId = 1L;
        LoanRequest lr = LoanRequest.builder()
                .id(loanRequestId)
                .amount(validLoanRequestDTO.getAmount())
                .term(validLoanRequestDTO.getTerm())
                .email(validLoanRequestDTO.getEmail())
                .loanTypeId(validLoanRequestDTO.getLoanTypeId())
                .build();
        when(tokenProvider.validateToken(anyString())).thenReturn(true);
        when(tokenProvider.getEmailFromToken(anyString())).thenReturn("test@crediya.com");
        when(tokenProvider.getRoleFromToken(anyString())).thenReturn("ADVISOR");
        when(getLoanRequestsUseCase.execute(anyString())).thenReturn(Flux.just(lr));
        webTestClient.get()
                .uri("/api/v1/loan-request?email={email}", validLoanRequestDTO.getEmail())
                .accept(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.AUTHORIZATION, "Bearer faketoken123")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.message").isEqualTo("Loan requests retrieved successfully")
                .jsonPath("$.errors").isEmpty();
    }

    @Test
    void getLoanRequests_NotFound_With_Email() {
        String email = validLoanRequestDTO.getEmail();
        when(tokenProvider.validateToken(anyString())).thenReturn(true);
        when(tokenProvider.getEmailFromToken(anyString())).thenReturn("test@crediya.com");
        when(tokenProvider.getRoleFromToken(anyString())).thenReturn("ADVISOR");
        when(getLoanRequestsUseCase.execute(anyString()))
                .thenReturn(Flux.error(new LoanRequestNotFoundByEmailException(
                        "No loan requests found for email: " + email)));

        webTestClient.get()
                .uri("/api/v1/loan-request?email={email}", email)
                .accept(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.AUTHORIZATION, "Bearer faketoken123")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.success").isEqualTo(false)
                .jsonPath("$.message").isEqualTo("Not Found")
                .jsonPath("$.errors[0]").isEqualTo("No loan requests found for email: " + email);
    }

}
