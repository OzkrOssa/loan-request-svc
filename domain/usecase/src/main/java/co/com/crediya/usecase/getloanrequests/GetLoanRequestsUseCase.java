package co.com.crediya.usecase.getloanrequests;

import co.com.crediya.model.loanrequest.LoanRequest;
import co.com.crediya.model.loanrequest.gateways.ILoanRequestRepository;
import co.com.crediya.usecase.getloanrequest.exception.LoanRequestNotFoundByEmailException;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;

@RequiredArgsConstructor
public class GetLoanRequestsUseCase implements IGetLoanRequestsUseCase{
    private final ILoanRequestRepository loanRequestRepository;

    @Override
    public Flux<LoanRequest> execute(String email) {
        if (email != null && !email.isEmpty()) {
            return loanRequestRepository.findByEmail(email)
                    .flux()
                    .switchIfEmpty(Flux.error(
                            new LoanRequestNotFoundByEmailException(
                                    "No loan requests found for email: " + email
                            )
                    ));
        }
        return loanRequestRepository.findAll();
    }

}
