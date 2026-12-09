package com.example.banking.account;

import com.example.banking.account.dto.AccountResponseDTO;
import com.example.banking.account.dto.CreateAccountDTO;
import com.example.banking.entities.Account;
import com.example.banking.mappers.AccountDTOMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RequiredArgsConstructor
@Service
public class AccountService {
    private final Map<Integer, Account> accounts = new HashMap<>();
    private final AccountDTOMapper accountDTOMapper;
    private int nextId = 1;

    public AccountResponseDTO create(CreateAccountDTO dto) {
        int id = nextId++;
        Account account = new Account(id, dto.getIban(), dto.getOwnerName(), dto.getBalance());
        accounts.put(account.getId(), account);
        log.info("Account created with ID {}", id);
        return accountDTOMapper.toDTO(account);
    }

    public AccountResponseDTO findAccountResponse(int id) {
        return accountDTOMapper.toDTO(findById(id));
    }

    public Account findById(int id) {
        Account account = accounts.get(id);
        if (account == null) {
            log.warn("Account with {} id not found", id);
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Account not found"
            );
        }
        return account;
    }
}
