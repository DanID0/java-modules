package com.example.banking.account;

import com.example.banking.account.dto.CreateAccountDTO;
import com.example.banking.entities.Account;
import com.example.banking.entities.Transaction;
import com.example.banking.transaction.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/account")
@RequiredArgsConstructor
public class AccountController {
    private final AccountService accountService;
    private final TransactionService transactionService;

    @PostMapping
    public Account create(@Valid @RequestBody CreateAccountDTO dto) {
        return accountService.create(dto);
    }

    @GetMapping("/{id}")
    public Account findById(@PathVariable("id") int id) {
        return accountService.findById(id);
    }

    @GetMapping("/{id}/transactions")
    public List<Transaction> findTransactions(@PathVariable("id") int id) {
        return transactionService.findTransactions(id);
    }

}
