package com.example.banking.mappers;

import com.example.banking.entities.Account;
import com.example.banking.entities.Transfer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TransferDTOMapperTest {

    @Test
    void shouldMapTransferToDTO() {
        Account sender = new Account(
                1, "LV123456789", "Maksim Zamovskiy", new BigDecimal("100")
        );

        Account receiver = new Account(
                2, "LV987654321", "Damian G", new BigDecimal("200")
        );

        LocalDateTime createdAt = LocalDateTime.now();

        Transfer transfer = new Transfer(
                3, sender, receiver, new BigDecimal("50"),
                createdAt, "Test transfer"
        );

        TransferDTOMapper mapper = new TransferDTOMapper();

        var result = mapper.toDTO(transfer);

        assertEquals(3, result.getId());
        assertEquals(1, result.getSendAccountId());
        assertEquals(2, result.getRecAccountId());
        assertEquals(new BigDecimal("50"), result.getAmount());
        assertEquals("Test transfer", result.getNote());
        assertEquals(createdAt, result.getCreatedAt());
    }
}