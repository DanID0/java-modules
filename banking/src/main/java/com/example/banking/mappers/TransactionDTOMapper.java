package com.example.banking.mappers;

import com.example.banking.entities.Transaction;
import com.example.banking.transaction.dto.TransactionResponseDTO;
import org.springframework.stereotype.Component;

@Component
public class TransactionDTOMapper {

    public TransactionResponseDTO toDTO(Transaction transaction) {
        return new TransactionResponseDTO(
                transaction.getId(),
                transaction.getAccount().getId(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getNote(),
                transaction.getCreatedAt()


        );
    }
}
