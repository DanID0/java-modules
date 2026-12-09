package com.example.banking.transaction;

import com.example.banking.account.AccountService;
import com.example.banking.entities.Account;
import com.example.banking.entities.Transaction;
import com.example.banking.mappers.TransactionDTOMapper;
import com.example.banking.transaction.dto.CreateTransactionDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TransactionServiceTest {

    private AccountService accountService;
    private TransactionService transactionService;
    private Account account;

    @BeforeEach
    void setUp() {
        accountService = mock(AccountService.class);

        transactionService = new TransactionService(
                accountService, new TransactionDTOMapper()
        );

        account = new Account(
                1, "LV123456789", "Maksim Mikrofonov",
                new BigDecimal("100")
        );

        when(accountService.findById(1)).thenReturn(account);
    }

    private CreateTransactionDTO createDTO(
            Transaction.Type type, String amount
    ) {
        CreateTransactionDTO dto = new CreateTransactionDTO();
        dto.setAccountId(1);
        dto.setType(type);
        dto.setAmount(amount == null ? null : new BigDecimal(amount));
        dto.setNote("Test transaction");
        return dto;
    }

    @Test
    void shouldDepositMoney() {
        var result = transactionService.create(
                createDTO(Transaction.Type.DEPOSIT, "50")
        );

        assertEquals(new BigDecimal("150"), account.getBalance());
        assertEquals(Transaction.Type.DEPOSIT, result.getType());
        assertEquals(new BigDecimal("50"), result.getAmount());
    }

    @Test
    void shouldWithdrawMoney() {
        var result = transactionService.create(
                createDTO(Transaction.Type.WITHDRAWAL, "30")
        );

        assertEquals(new BigDecimal("70"), account.getBalance());
        assertEquals(Transaction.Type.WITHDRAWAL, result.getType());
    }

    @Test
    void shouldAllowOneEuroDeposit() {
        transactionService.create(
                createDTO(Transaction.Type.DEPOSIT, "1")
        );

        assertEquals(new BigDecimal("101"), account.getBalance());
    }

    @Test
    void shouldRejectInsufficientFunds() {
        var exception = assertThrows(
                ResponseStatusException.class,
                () -> transactionService.create(
                        createDTO(Transaction.Type.WITHDRAWAL, "500")
                )
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals(new BigDecimal("100"), account.getBalance());
        assertTrue(transactionService.findTransactions(1).isEmpty());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"0", "-10"})
    void shouldRejectInvalidAmount(String amount) {
        var exception = assertThrows(
                ResponseStatusException.class,
                () -> transactionService.create(
                        createDTO(Transaction.Type.DEPOSIT, amount)
                )
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals(new BigDecimal("100"), account.getBalance());
    }

    @Test
    void shouldFindTransactionsForCorrectAccount() {
        Account otherAccount = new Account(
                2, "LV987654321", "Jane Smith", BigDecimal.ZERO
        );

        when(accountService.findById(2)).thenReturn(otherAccount);

        transactionService.create(
                createDTO(Transaction.Type.DEPOSIT, "20")
        );

        var otherDTO = createDTO(Transaction.Type.DEPOSIT, "30");
        otherDTO.setAccountId(2);
        transactionService.create(otherDTO);

        var result = transactionService.findTransactions(1);

        assertEquals(1, result.size());
        assertEquals(1, result.getFirst().getAccountId());
        assertEquals(new BigDecimal("20"), result.getFirst().getAmount());
    }

    @Test
    void shouldNotConsumeIdWhenTransactionFails() {
        assertThrows(
                ResponseStatusException.class,
                () -> transactionService.create(
                        createDTO(Transaction.Type.WITHDRAWAL, "500")
                )
        );

        var result = transactionService.create(
                createDTO(Transaction.Type.DEPOSIT, "10")
        );

        assertEquals(1, result.getId());
    }
}