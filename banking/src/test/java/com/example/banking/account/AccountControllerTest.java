package com.example.banking.account;

import com.example.banking.account.dto.AccountResponseDTO;
import com.example.banking.account.dto.CreateAccountDTO;
import com.example.banking.entities.Transaction;
import com.example.banking.exception.GlobalExceptionHandler;
import com.example.banking.transaction.TransactionService;
import com.example.banking.transaction.dto.TransactionResponseDTO;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AccountControllerTest {

    private final AccountService accountService = mock(AccountService.class);
    private final TransactionService transactionService = mock(TransactionService.class);

    private final MockMvc mvc = standaloneSetup(
            new AccountController(accountService, transactionService)
    ).setControllerAdvice(new GlobalExceptionHandler())
            .build();

    private final AccountResponseDTO account = new AccountResponseDTO(
            1, "LV123456789", "John Smith", new BigDecimal("100")
    );

    private String body(String ownerName) {
        return """
                {"iban":"LV123456789","ownerName":"%s","balance":100}
                """.formatted(ownerName);
    }

    @Test
    void shouldCreateAccount() throws Exception {
        when(accountService.create(any(CreateAccountDTO.class))).thenReturn(account);

        mvc.perform(post("/account")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("Maksim Mikrofonov")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.balance").value(100));
    }

    @Test
    void shouldFindAccount() throws Exception {
        when(accountService.findAccountResponse(1)).thenReturn(account);

        mvc.perform(get("/account/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ownerName").value("John Smith"));
    }

    @Test
    void shouldReturn404() throws Exception {
        when(accountService.findAccountResponse(999))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Account not found"
                ));
        mvc.perform(get("/account/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Account not found"));
    }

    @Test
    void shouldRejectInvalidAccount() throws Exception {
        mvc.perform(post("/account")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("ownerName: must not be blank"));

        verifyNoInteractions(accountService);
    }

    @Test
    void shouldReturnTransactions() throws Exception {
        var transaction = new TransactionResponseDTO(
                1, 1, Transaction.Type.DEPOSIT,
                BigDecimal.TEN, "Deposit", LocalDateTime.now()
        );

        when(transactionService.findTransactions(1))
                .thenReturn(List.of(transaction));

        mvc.perform(get("/account/1/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].accountId").value(1))
                .andExpect(jsonPath("$[0].amount").value(10));
    }
}