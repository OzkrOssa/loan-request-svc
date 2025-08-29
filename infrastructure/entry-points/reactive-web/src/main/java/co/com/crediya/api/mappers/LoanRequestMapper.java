package co.com.crediya.api.mappers;

import co.com.crediya.api.dtos.LoanRequestDTO;
import co.com.crediya.api.dtos.ResponseDTO;
import co.com.crediya.model.loanrequest.LoanRequest;

public class LoanRequestMapper {
    private LoanRequestMapper() {
        throw new IllegalStateException("Utility class");
    }

    public static LoanRequest toDomain(LoanRequestDTO dto){
        return LoanRequest.builder()
                .amount(dto.getAmount())
                .term(dto.getTerm())
                .email(dto.getEmail())
                .loanTypeId(dto.getLoanTypeId())
                .build();
    }
    public static ResponseDTO toResponse(LoanRequest loanRequest){
        ResponseDTO<Object> dto = ResponseDTO.builder()
                .success(true)
                .message("Loan request created successfully")
                .data(loanRequest)
                .errors(null)
                .build();
        return dto;
    }
}
