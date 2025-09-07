package co.com.crediya.model.loanrequest;

import co.com.crediya.model.user.User;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder(toBuilder = true)
public class LoanRequest {
    private Long id;
    private Long amount;
    private Integer term;
    private String email;
    private Long loanStateId;
    private Long loanTypeId;

    private User user;
}
