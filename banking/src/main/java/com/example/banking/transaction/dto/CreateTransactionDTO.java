package com.example.banking.transaction.dto;


import com.example.banking.entities.Transaction;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;


import java.math.BigDecimal;

@Getter
@Setter
public class CreateTransactionDTO {

    @NotNull
    private Integer accountId;

    @NotNull
    private Transaction.Type type;

    @NotNull
    @Positive
    private BigDecimal amount;


    private String note;
}
