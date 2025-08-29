package co.com.crediya.api;

import co.com.crediya.api.dtos.LoanRequestDTO;
import co.com.crediya.api.dtos.ResponseDTO;
import co.com.crediya.api.mappers.LoanRequestMapper;
import co.com.crediya.usecase.createloanrequest.ICreateLoanRequestUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.stereotype.Component;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.Validator;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class Handler {

    private final ICreateLoanRequestUseCase createLoanRequestUseCase;
    private final Validator validator;

    public Mono<ServerResponse> createLoanRequest(ServerRequest serverRequest) {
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

                    var domain = LoanRequestMapper.toDomain(dto);
                    return createLoanRequestUseCase.execute(domain)
                            .map(LoanRequestMapper::toResponse)
                            .flatMap(resp -> ServerResponse.ok().bodyValue(resp));
                }));
    }
}
