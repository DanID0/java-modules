package com.example.banking.transaction;

import com.example.banking.account.AccountService;
import com.example.banking.entities.Account;
import com.example.banking.entities.Transaction;
import com.example.banking.transaction.dto.CreateTransactionDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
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
    private int nextId = 1;

    public Transaction create(CreateTransactionDTO dto) {
        int id = nextId++;
        Account account = accountService.findById(dto.getAccountId());
        if (dto.getType() == Transaction.Type.DEPOSIT) {
            deposit(account, dto.getAmount());
        } else if (dto.getType() == Transaction.Type.WITHDRAWAL) {
            withdraw(account, dto.getAmount());
        }
        Transaction transaction = new Transaction(id, account, dto.getType(), dto.getAmount(), LocalDateTime.now(), dto.getNote());
        transactions.add(transaction);

        return transaction;
    }

    private void deposit(Account account, BigDecimal amount) {

        account.setBalance(account.getBalance().add(amount));
    }

    private void withdraw(Account account, BigDecimal amount) {
        if (account.getBalance().compareTo(amount) < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Insufficient Funds"
            );
        }
        account.setBalance(account.getBalance().subtract(amount));
    }

    public List<Transaction> findTransactions(int accountId) {
        accountService.findById(accountId);
        return transactions.stream()
                .filter(transactions -> transactions.getAccount().getId() == accountId)
                .toList();

    }
}
