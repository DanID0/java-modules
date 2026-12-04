package com.example.banking.transfer.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CreateTransferDTO {

    @NotNull
    @Positive
    private Integer sendAccountId;

    @NotNull
    @Positive
    private Integer recAccountId;

    @NotNull
    @Positive
    private BigDecimal amount;
    
    private String note;
}
