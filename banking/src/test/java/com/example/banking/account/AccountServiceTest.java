package com.example.banking.account;

import com.example.banking.account.dto.CreateAccountDTO;
import com.example.banking.mappers.AccountDTOMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class AccountServiceTest {

    private AccountService accountService;

    @BeforeEach
    void setUp() {
        accountService = new AccountService(new AccountDTOMapper());
    }

    private CreateAccountDTO createDTO() {
        CreateAccountDTO dto = new CreateAccountDTO();
        dto.setIban("LV123456789");
        dto.setOwnerName("Maksim Mikrofonov");
        dto.setBalance(new BigDecimal("100"));
        return dto;
    }

    @Test
    void shouldCreateAccount() {
        var result = accountService.create(createDTO());

        assertEquals(1, result.getId());
        assertEquals("LV123456789", result.getIban());
        assertEquals("Maksim Mikrofonov", result.getOwnerName());
        assertEquals(new BigDecimal("100"), result.getBalance());
    }

    @Test
    void shouldFindAccountById() {
        var created = accountService.create(createDTO());
        var result = accountService.findById(created.getId());

        assertEquals(created.getId(), result.getId());
        assertEquals(created.getIban(), result.getIban());
    }

    @Test
    void shouldReturnAccountResponseDTO() {
        var created = accountService.create(createDTO());
        var result = accountService.findAccountResponse(created.getId());

        assertEquals(created.getId(), result.getId());
        assertEquals(created.getOwnerName(), result.getOwnerName());
        assertEquals(created.getBalance(), result.getBalance());
    }

    @Test
    void shouldThrowExceptionWhenAccountNotFound() {
        var exception = assertThrows(
                ResponseStatusException.class,
                () -> accountService.findById(999)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void shouldGenerateUniqueAccountIds() {
        var first = accountService.create(createDTO());
        var second = accountService.create(createDTO());

        assertNotEquals(first.getId(), second.getId());
    }
}