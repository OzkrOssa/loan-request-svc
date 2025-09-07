package co.com.crediya.api;

import co.com.crediya.api.dtos.LoanRequestDTO;
import co.com.crediya.api.dtos.ResponseDTO;
import co.com.crediya.api.mappers.LoanRequestMapper;
import co.com.crediya.usecase.createloanrequest.ICreateLoanRequestUseCase;
import co.com.crediya.usecase.getloanrequest.IGetLoanRequestUseCase;
import co.com.crediya.usecase.getloanrequests.IGetLoanRequestsUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.stereotype.Component;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.Validator;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static java.lang.Long.parseLong;

@Component
@RequiredArgsConstructor
public class Handler {

    private final ICreateLoanRequestUseCase createLoanRequestUseCase;
    private final IGetLoanRequestUseCase getLoanRequestUseCase;
    private final IGetLoanRequestsUseCase getLoanRequestsUseCase;
    private final Validator validator;

    public Mono<ServerResponse> health(ServerRequest request){
        Map<String, Object> status = Map.of(
                "server_status", "OK",
                "timestamp", Instant.now().toString(),
                "service", "AuthService"
        );
        return ServerResponse.ok().bodyValue(status);
    }

    @PreAuthorize("hasRole('USER')")
    public Mono<ServerResponse> createLoanRequest(ServerRequest serverRequest) {
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .flatMap(auth -> {
                    String emailFromToken = auth.getName();

                    return serverRequest.bodyToMono(LoanRequestDTO.class)
                            .flatMap(dto -> Mono.defer(() -> {
                                BindingResult errors = new BeanPropertyBindingResult(dto, "loanRequestDTO");
                                validator.validate(dto, errors);

                                if (errors.hasErrors()) {
                                    var errorMessages = errors.getAllErrors().stream()
                                            .map(DefaultMessageSourceResolvable::getDefaultMessage)
                                            .toList();

                                    ResponseDTO<Void> response = ResponseDTO.<Void>builder()
                                            .success(false)
                                            .message("Validation error")
                                            .errors(errorMessages)
                                            .build();

                                    return ServerResponse.badRequest().bodyValue(response);
                                }

                                if (!dto.getEmail().equals(emailFromToken)) {
                                    return ServerResponse.status(HttpStatus.FORBIDDEN)
                                            .bodyValue(ResponseDTO.<Void>builder()
                                                    .success(false)
                                                    .message("Forbidden")
                                                    .errors(List.of("Cant create loan requests for other users"))
                                                    .build());
                                }

                                var domain = LoanRequestMapper.toDomain(dto);

                                return createLoanRequestUseCase.execute(domain)
                                        .flatMap(resp -> {
                                            var response = LoanRequestMapper.toResponse(resp, "Loan request created successfully");
                                            return ServerResponse.ok().bodyValue(response);
                                        });
                            }));
                });
    }


    @PreAuthorize("hasRole('ADVISOR')")
    public Mono<ServerResponse> getLoanRequestById(ServerRequest request) {
        String id = request.pathVariable("id");
        return getLoanRequestUseCase.execute(parseLong(id))
                .flatMap(resp -> {
                    var response = LoanRequestMapper.toResponse(resp, "Loan request retrieved successfully");
                    return ServerResponse.ok().bodyValue(response);
                });
    }

    @PreAuthorize("hasRole('ADVISOR')")
    public Mono<ServerResponse> getLoanRequests(ServerRequest request) {
        Long loanStateId = request.queryParam("state")
                .map(Long::parseLong)
                .orElse(null);

        int page = request.queryParam("page")
                .map(Integer::parseInt)
                .orElse(1);

        int size = request.queryParam("size")
                .map(Integer::parseInt)
                .orElse(10);

        return getLoanRequestsUseCase.execute(page, size, loanStateId)
                .flatMap(pageResult -> {
                    var response = ResponseDTO.builder()
                            .success(true)
                            .message("Loan requests retrieved successfully")
                            .data(pageResult)
                            .errors(null)
                            .build();
                    return ServerResponse.ok().bodyValue(response);
                });
    }



}
