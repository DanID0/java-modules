package com.example.banking.transaction;

import com.example.banking.account.AccountService;
import com.example.banking.entities.Account;
import com.example.banking.entities.Transaction;
import com.example.banking.mappers.TransactionDTOMapper;
import com.example.banking.transaction.dto.CreateTransactionDTO;
import com.example.banking.transaction.dto.TransactionResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {
    private final AccountService accountService;
    private final List<Transaction> transactions = new ArrayList<>();
    private final TransactionDTOMapper transactionDTOMapper;
    private int nextId = 1;

    public TransactionResponseDTO create(@Valid @RequestBody CreateTransactionDTO dto) {

        Account account = accountService.findById(dto.getAccountId());
        switch (dto.getType()) {
            case DEPOSIT -> deposit(account, dto.getAmount());
            case WITHDRAWAL -> withdraw(account, dto.getAmount());
            default -> throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Unsupported transaction type"
            );
        }
        int id = nextId++;
        Transaction transaction = new Transaction(id, account, dto.getType(), dto.getAmount(), LocalDateTime.now(), dto.getNote());
        transactions.add(transaction);

        return transactionDTOMapper.toDTO(transaction);

    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "You can't use negative numbers"
            );
        }
    }

    public void deposit(Account account, BigDecimal amount) {
        validateAmount(amount);
        account.setBalance(account.getBalance().add(amount));
    }

    public void withdraw(Account account, BigDecimal amount) {
        validateAmount(amount);
        if (account.getBalance().compareTo(amount) < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Insufficient Funds"
            );
        }
        account.setBalance(account.getBalance().subtract(amount));
    }

    public List<TransactionResponseDTO> findTransactions(int accountId) {
        accountService.findById(accountId);
        return transactions.stream()
                .filter(transactions -> transactions.getAccount().getId() == accountId)
                .map(transactionDTOMapper::toDTO)
                .toList();

    }
}
