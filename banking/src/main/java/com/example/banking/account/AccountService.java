package com.example.banking.account;

import com.example.banking.account.dto.CreateAccountDTO;
import com.example.banking.entities.Account;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;

@Service
public class AccountService {
    private final Map<Integer, Account> accounts = new HashMap<>();
    private int nextId = 1;

    public Account create(CreateAccountDTO dto) {
        int id = nextId++;
        Account account = new Account(id, dto.getIban(), dto.getOwnerName(), dto.getBalance());
        accounts.put(account.getId(), account);
        return account;
    }

    public Account findById(int id) {
        Account account = accounts.get(id);
        if (account == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Account not found"
            );
        }
        return account;
    }
}
