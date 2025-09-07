package co.com.crediya.api.config;

import co.com.crediya.api.Handler;
import co.com.crediya.api.RouterRest;
import co.com.crediya.config.SecurityConfig;
import co.com.crediya.model.loanrequest.gateways.ILoanRequestRepository;
import co.com.crediya.model.tokenprovider.TokenProvider;
import co.com.crediya.usecase.createloanrequest.ICreateLoanRequestUseCase;
import co.com.crediya.usecase.getloanrequest.IGetLoanRequestUseCase;
import co.com.crediya.usecase.getloanrequests.IGetLoanRequestsUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.validation.Validator;

@ContextConfiguration(classes = {RouterRest.class, Handler.class})
@WebFluxTest
@Import({CorsConfig.class, SecurityHeadersConfig.class, SecurityConfig.class})
class ConfigTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private ICreateLoanRequestUseCase createLoanRequestUseCase;
    @MockitoBean
    private IGetLoanRequestUseCase getLoanRequestUseCase;
    @MockitoBean
    private IGetLoanRequestsUseCase getLoanRequestsUseCase;
    @MockitoBean
    private Validator validator;
    @MockitoBean
    private TokenProvider tokenProvider;

    @Test
    void corsConfigurationShouldAllowOrigins() {
        webTestClient.get()
                .uri("/api/v1/health")
                .exchange()
                .expectStatus().isOk()
                .expectHeader().valueEquals("Content-Security-Policy",
                        "default-src 'self'; frame-ancestors 'self'; form-action 'self'")
                .expectHeader().valueEquals("Strict-Transport-Security", "max-age=31536000;")
                .expectHeader().valueEquals("X-Content-Type-Options", "nosniff")
                .expectHeader().valueEquals("Server", "")
                .expectHeader().valueEquals("Cache-Control", "no-store")
                .expectHeader().valueEquals("Pragma", "no-cache")
                .expectHeader().valueEquals("Referrer-Policy", "strict-origin-when-cross-origin");
    }

}