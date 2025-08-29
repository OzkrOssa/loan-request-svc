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
@Table("loan_types")
public class LoanTypeEntity {
    @Id
    private Long id;
    private String name;
    @Column("min_amount")
    private Long minAmount;
    @Column("max_amount")
    private Long maxAmount;
    @Column("interest_rate")
    private Integer interestRate;
    @Column("automatic_validation")
    private Boolean automaticValidation;
}