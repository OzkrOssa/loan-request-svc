package co.com.crediya.usecase.getloanrequest;

import co.com.crediya.model.loanrequest.LoanRequest;
import co.com.crediya.model.loanrequest.gateways.ILoanRequestRepository;
import co.com.crediya.usecase.getloanrequest.exception.LoanRequestNotFoundByIdException;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class GetLoanRequestUseCase implements IGetLoanRequestUseCase {
    private final ILoanRequestRepository loanRequestRepo;

    @Override
    public Mono<LoanRequest> execute(Long id) {
        return loanRequestRepo.findById(id)
                .switchIfEmpty(Mono.error(new LoanRequestNotFoundByIdException("No loan requests found for id: " + id)));
    }
}
