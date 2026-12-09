package com.example.banking.mappers;

import com.example.banking.account.dto.AccountResponseDTO;
import com.example.banking.entities.Account;
import org.springframework.stereotype.Component;

@Component
public class AccountDTOMapper {

    public AccountResponseDTO toDTO(Account account) {
        return new AccountResponseDTO(
                account.getId(),
                account.getIban(),
                account.getOwnerName(),
                account.getBalance()

        );
    }
}
