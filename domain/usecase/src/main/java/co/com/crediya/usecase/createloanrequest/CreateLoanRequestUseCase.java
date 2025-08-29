package co.com.crediya.usecase.createloanrequest;

import co.com.crediya.model.loanrequest.LoanRequest;
import co.com.crediya.model.loanrequest.gateways.ILoanRequestRepository;
import co.com.crediya.model.loantype.gateways.ILoanTypeRepository;
import co.com.crediya.usecase.createloanrequest.exception.LoanTypeNotFoundException;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class CreateLoanRequestUseCase implements ICreateLoanRequestUseCase{
    private final ILoanRequestRepository loanRequestRepo;
    private final ILoanTypeRepository loanTypeRepo;

    @Override
    public Mono<LoanRequest> execute(LoanRequest loanRequest) {
        return loanTypeRepo.existsById(loanRequest.getLoanTypeId())
                .flatMap(exists -> {
                    if (!exists) {
                        return Mono.error(new LoanTypeNotFoundException("Invalid loan type id"));
                    }
                    return loanRequestRepo.save(loanRequest);
                });
    }
}
