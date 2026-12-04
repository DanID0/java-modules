package com.example.banking.transaction.dto;

import com.example.banking.entities.Transaction;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class TransactionResponseDTO {
    private int id;
    private Integer accountId;

    private Transaction.Type type;

    private BigDecimal amount;

    private String note;

    private LocalDateTime createdAt;


}
