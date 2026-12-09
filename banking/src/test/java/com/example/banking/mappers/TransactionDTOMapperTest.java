package com.example.banking.mappers;

import com.example.banking.entities.Account;
import com.example.banking.entities.Transaction;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TransactionDTOMapperTest {

    @Test
    void shouldMapTransactionToDTO() {
        Account account = new Account(
                1, "LV123456789", "Maksim Mikrofonov", new BigDecimal("100")
        );

        LocalDateTime createdAt = LocalDateTime.now();

        Transaction transaction = new Transaction(
                2, account, Transaction.Type.DEPOSIT,
                new BigDecimal("50"), createdAt, "Test deposit"
        );

        TransactionDTOMapper mapper = new TransactionDTOMapper();

        var result = mapper.toDTO(transaction);

        assertEquals(2, result.getId());
        assertEquals(1, result.getAccountId());
        assertEquals(Transaction.Type.DEPOSIT, result.getType());
        assertEquals(new BigDecimal("50"), result.getAmount());
        assertEquals("Test deposit", result.getNote());
        assertEquals(createdAt, result.getCreatedAt());
    }
}