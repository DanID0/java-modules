package com.example.banking.account.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CreateAccountDTO {
    @NotBlank
    @Size(min = 8)
    private String iban;

    @NotBlank
    private String ownerName;
    
    @PositiveOrZero
    @NotNull
    private BigDecimal balance;


}
