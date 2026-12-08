package com.example.banking.transaction;

import com.example.banking.entities.Transaction;
import com.example.banking.exception.GlobalExceptionHandler;
import com.example.banking.transaction.dto.CreateTransactionDTO;
import com.example.banking.transaction.dto.TransactionResponseDTO;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class TransactionControllerTest {

    private final TransactionService service = mock(TransactionService.class);

    private final MockMvc mvc = standaloneSetup(
            new TransactionController(service)
    ).setControllerAdvice(new GlobalExceptionHandler())
            .build();

    private String body(int amount, String type) {
        return """
                {"accountId":1,"type":"%s","amount":%d,"note":"Test"}
                """.formatted(type, amount);
    }

    @Test
    void shouldCreateTransaction() throws Exception {
        var response = new TransactionResponseDTO(
                1, 1, Transaction.Type.DEPOSIT,
                BigDecimal.ONE, "Test", LocalDateTime.now()
        );

        when(service.create(any(CreateTransactionDTO.class))).thenReturn(response);

        mvc.perform(post("/transaction")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(1, "DEPOSIT")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amount").value(1))
                .andExpect(jsonPath("$.type").value("DEPOSIT"));
    }

    @Test
    void shouldRejectInvalidAmount() throws Exception {
        mvc.perform(post("/transaction")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(-10, "DEPOSIT")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("amount: must be greater than 0"));

        verifyNoInteractions(service);
    }

    @Test
    void shouldReturn400WhenFundsAreInsufficient() throws Exception {
        when(service.create(any(CreateTransactionDTO.class)))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Insufficient Funds"
                ));

        mvc.perform(post("/transaction")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(500, "WITHDRAWAL")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Insufficient Funds"));
    }
}