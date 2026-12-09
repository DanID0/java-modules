package com.example.banking.mappers;

import com.example.banking.entities.Account;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AccountDTOMapperTest {

    @Test
    void shouldMapAccountToDTO() {
        Account account = new Account(
                1, "LV123456789", "Maksim Mikrofonov", new BigDecimal("100")
        );

        AccountDTOMapper mapper = new AccountDTOMapper();

        var result = mapper.toDTO(account);

        assertEquals(1, result.getId());
        assertEquals("LV123456789", result.getIban());
        assertEquals("Maksim Mikrofonov", result.getOwnerName());
        assertEquals(new BigDecimal("100"), result.getBalance());
    }
}