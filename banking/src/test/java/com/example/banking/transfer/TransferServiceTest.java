package com.example.banking.transfer;

import com.example.banking.account.AccountService;
import com.example.banking.entities.Account;
import com.example.banking.mappers.TransactionDTOMapper;
import com.example.banking.mappers.TransferDTOMapper;
import com.example.banking.transaction.TransactionService;
import com.example.banking.transfer.dto.CreateTransferDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TransferServiceTest {

    private AccountService accountService;
    private TransferService transferService;
    private Account sender;
    private Account receiver;

    @BeforeEach
    void setUp() {
        accountService = mock(AccountService.class);

        TransactionService transactionService = new TransactionService(
                accountService, new TransactionDTOMapper()
        );

        transferService = new TransferService(
                accountService,
                transactionService,
                new TransferDTOMapper()
        );

        sender = new Account(
                1, "LV123456789", "Maksim Zamovsky",
                new BigDecimal("100")
        );

        receiver = new Account(
                2, "LV987654321", "Damians G",
                new BigDecimal("200")
        );

        when(accountService.findById(1)).thenReturn(sender);
        when(accountService.findById(2)).thenReturn(receiver);
    }

    private CreateTransferDTO createDTO(
            int senderId, int receiverId, String amount
    ) {
        CreateTransferDTO dto = new CreateTransferDTO();
        dto.setSendAccountId(senderId);
        dto.setRecAccountId(receiverId);
        dto.setAmount(new BigDecimal(amount));
        dto.setNote("Test transfer");
        return dto;
    }

    @Test
    void shouldTransferMoneyBetweenAccounts() {
        var result = transferService.create(createDTO(1, 2, "50"));

        assertEquals(new BigDecimal("50"), sender.getBalance());
        assertEquals(new BigDecimal("250"), receiver.getBalance());

        assertEquals(1, result.getSendAccountId());
        assertEquals(2, result.getRecAccountId());
        assertEquals(new BigDecimal("50"), result.getAmount());
    }

    @Test
    void shouldRejectTransferToSameAccount() {
        var exception = assertThrows(
                ResponseStatusException.class,
                () -> transferService.create(createDTO(1, 1, "50"))
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals(new BigDecimal("100"), sender.getBalance());
    }

    @Test
    void shouldRejectTransferWithInsufficientFunds() {
        var exception = assertThrows(
                ResponseStatusException.class,
                () -> transferService.create(createDTO(1, 2, "500"))
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals(new BigDecimal("100"), sender.getBalance());
        assertEquals(new BigDecimal("200"), receiver.getBalance());
    }

    @Test
    void shouldRejectTransferToNonexistentAccount() {
        when(accountService.findById(999)).thenThrow(
                new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Account not found"
                )
        );

        var exception = assertThrows(
                ResponseStatusException.class,
                () -> transferService.create(createDTO(1, 999, "50"))
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals(new BigDecimal("100"), sender.getBalance());
    }

    @Test
    void shouldRejectNegativeTransferAmount() {
        var exception = assertThrows(
                ResponseStatusException.class,
                () -> transferService.create(createDTO(1, 2, "-50"))
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals(new BigDecimal("100"), sender.getBalance());
        assertEquals(new BigDecimal("200"), receiver.getBalance());
    }

    @Test
    void shouldNotConsumeIdWhenTransferFails() {
        assertThrows(
                ResponseStatusException.class,
                () -> transferService.create(createDTO(1, 2, "500"))
        );

        var result = transferService.create(createDTO(1, 2, "50"));

        assertEquals(1, result.getId());
    }
}