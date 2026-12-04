package com.example.banking.transfer.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class TransferResponseDTO {
    private int id;

    private Integer sendAccountId;

    private Integer recAccountId;

    private BigDecimal amount;

    private String note;

    private LocalDateTime createdAt;
}
