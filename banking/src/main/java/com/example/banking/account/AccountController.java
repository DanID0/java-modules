package com.example.banking.account;

import com.example.banking.account.dto.AccountResponseDTO;
import com.example.banking.account.dto.CreateAccountDTO;
import com.example.banking.entities.Account;
import com.example.banking.entities.Transaction;
import com.example.banking.transaction.TransactionService;
import com.example.banking.transaction.dto.TransactionResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/account")
@RequiredArgsConstructor
public class AccountController {
    private final AccountService accountService;
    private final TransactionService transactionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponseDTO create(@Valid @RequestBody CreateAccountDTO dto) {
        return accountService.create(dto);
    }

    @GetMapping("/{id}")
    public AccountResponseDTO findById(@PathVariable("id") int id) {
        return accountService.findAccountResponse(id);
    }

    @GetMapping("/{id}/transactions")
    public List<TransactionResponseDTO> findTransactions(@PathVariable("id") int id) {
        return transactionService.findTransactions(id);
    }

}
