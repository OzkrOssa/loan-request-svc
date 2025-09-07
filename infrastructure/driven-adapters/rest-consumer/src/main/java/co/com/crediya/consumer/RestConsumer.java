package co.com.crediya.consumer;

import co.com.crediya.model.user.User;
import co.com.crediya.model.userserviceclient.IUserServiceClient;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class RestConsumer implements IUserServiceClient {
    private final WebClient client;


    @CircuitBreaker(name = "getUserByEmail")
    @Override
    public Mono<User> getUserByEmail(String email) {
        return ReactiveSecurityContextHolder.getContext()
                .map(securityContext -> securityContext.getAuthentication().getCredentials())
                .cast(String.class)
                .flatMap(token ->
                        client.get()
                                .uri("/{email}", email)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                                .retrieve()
                                .bodyToMono(new ParameterizedTypeReference<ObjectResponse<User>>() {})
                                .map(res -> {
                                    var data = res.getData();
                                    return User.builder()
                                            .id(data.getId())
                                            .firstName(data.getFirstName())
                                            .lastName(data.getLastName())
                                            .email(data.getEmail())
                                            .document(data.getDocument())
                                            .baseSalary(data.getBaseSalary())
                                            .build();
                                })
                );
    }
}
