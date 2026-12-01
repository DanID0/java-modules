package com.example.banking.transfer.dto;


import com.example.banking.entities.Transaction;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;


import java.math.BigDecimal;

@Getter
@Setter
public class CreateTransferDTO {

    @NotNull
    private Integer accountId;

    @NotNull
    private Transaction.Type type;
    @NotNull
    @Min(5)
    private BigDecimal amount;


    private String note;
}
