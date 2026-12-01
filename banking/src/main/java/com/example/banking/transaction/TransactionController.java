package com.example.banking.transaction;

import com.example.banking.entities.Transaction;
import com.example.banking.transaction.dto.CreateTransactionDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/transaction")
@RequiredArgsConstructor
public class TransactionController {
    private final TransactionService transactionService;

    @PostMapping
    public Transaction create(@Valid @RequestBody CreateTransactionDTO dto) {
        return transactionService.create(dto);
    }

}
