package co.com.crediya.model.loanrequest;

import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@Builder(toBuilder = true)
public class LoanRequest {
    private Long id;
    private Long amount;
    private Integer term;
    private String email;
    private Long loanStateId;
    private Long loanTypeId;
}
