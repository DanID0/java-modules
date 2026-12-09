package com.example.banking.transaction;


import com.example.banking.transaction.dto.CreateTransactionDTO;
import com.example.banking.transaction.dto.TransactionResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transaction")
@RequiredArgsConstructor
public class TransactionController {
    private final TransactionService transactionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponseDTO create(@Valid @RequestBody CreateTransactionDTO dto) {
        return transactionService.create(dto);
    }

}
