package co.com.crediya.r2dbc.entities;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Getter
@Setter
@RequiredArgsConstructor
@Table("loan_requests")
public class LoanRequestEntity {
    @Id
    private Long id;
    private Long amount;
    private Integer term;
    private String email;
    @Column("loan_state_id")
    private Long loanStateId;
    @Column("loan_type_id")
    private Long loanTypeId;
}
