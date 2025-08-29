package co.com.crediya.api.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@RequiredArgsConstructor
public class LoanRequestDTO {
    @NotNull(message = "The amount is required")
    @Positive(message = "The amount must be a positive number")
    private Long amount;
    @NotNull(message = "The term is required")
    @Positive(message = "The term must be a positive number")
    private Integer term;
    @NotBlank(message = "The email is required")
    @Email(message = "The email must be valid")
    private String email;
    @NotNull(message = "The loan type id is required")
    @Positive(message = "The loan type id must be a positive number")
    private Long loanTypeId;
}
