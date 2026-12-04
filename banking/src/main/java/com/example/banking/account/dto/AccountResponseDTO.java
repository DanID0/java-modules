package com.example.banking.account.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class AccountResponseDTO {
    
    private int id;

    private String iban;

    private String ownerName;

    private BigDecimal balance;
}
