package com.example.banking.transfer;

import com.example.banking.exception.GlobalExceptionHandler;
import com.example.banking.transfer.dto.CreateTransferDTO;
import com.example.banking.transfer.dto.TransferResponseDTO;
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

class TransferControllerTest {

    private final TransferService service = mock(TransferService.class);

    private final MockMvc mvc = standaloneSetup(
            new TransferController(service)

    ).setControllerAdvice(new GlobalExceptionHandler()).build();

    private String body(int receiverId, int amount) {
        return """
                {"sendAccountId":1,"recAccountId":%d,"amount":%d,"note":"Test"}
                """.formatted(receiverId, amount);
    }

    @Test
    void shouldCreateTransfer() throws Exception {
        var response = new TransferResponseDTO(
                1, 1, 2, BigDecimal.TEN,
                "Test", LocalDateTime.now()
        );

        when(service.create(any(CreateTransferDTO.class))).thenReturn(response);

        mvc.perform(post("/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(2, 10)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sendAccountId").value(1))
                .andExpect(jsonPath("$.recAccountId").value(2))
                .andExpect(jsonPath("$.amount").value(10));
    }

    @Test
    void shouldRejectInvalidAmount() throws Exception {
        mvc.perform(post("/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(2, -10)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("amount: must be greater than 0"));

        verifyNoInteractions(service);
    }

    @Test
    void shouldRejectSameAccountTransfer() throws Exception {
        when(service.create(any(CreateTransferDTO.class)))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Transfer between 2 of the same account is impossible"
                ));

        mvc.perform(post("/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(1, 10)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message")
                        .value("Transfer between 2 of the same account is impossible"));
    }
}