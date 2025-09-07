package co.com.crediya.usecase.getloanrequests;

import co.com.crediya.model.loanrequest.LoanRequest;
import co.com.crediya.model.loanrequest.gateways.ILoanRequestRepository;
import co.com.crediya.model.pageresult.PageResult;
import co.com.crediya.model.userserviceclient.IUserServiceClient;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class GetLoanRequestsUseCase implements IGetLoanRequestsUseCase {
    private final ILoanRequestRepository loanRequestRepository;
    private final IUserServiceClient userServiceGateway;

    public Mono<PageResult<LoanRequest>> execute(int page, int size, Long loanStateId) {
        return loanRequestRepository.countByLoanStateId(loanStateId)
                .zipWith(loanRequestRepository.findByLoanStateId(loanStateId, page, size)
                        .flatMap(loanRequest ->
                                userServiceGateway.getUserByEmail(loanRequest.getEmail())
                                        .map(user -> {
                                            loanRequest.setUser(user);
                                            return loanRequest;
                                        })
                                        .onErrorResume(ex -> {
                                            System.out.println("No se pudo obtener el usuario: " + ex.getMessage());
                                            return Mono.just(loanRequest);
                                        })
                        )

                        .collectList()
                )
                .map(tuple -> PageResult.<LoanRequest>builder()
                        .totalElements(tuple.getT1())
                        .page(page)
                        .size(size)
                        .content(tuple.getT2())
                        .build()
                );
    }
}

