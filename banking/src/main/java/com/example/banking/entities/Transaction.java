package com.example.banking.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
public class Transaction {
    private int id;
    private Account account;
    private Type type;
    private BigDecimal amount;
    private LocalDateTime createdAt;
    private String note;

    public enum Type {
        DEPOSIT,
        WITHDRAWAL,
        TRANSFER
    }
}
