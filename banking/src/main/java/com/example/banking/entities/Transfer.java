package com.example.banking.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
public class Transfer {
    private int id;
    private Account account1;
    private Account account2;
    private BigDecimal amount;
    private LocalDateTime createdAt;
    private String note;

}
