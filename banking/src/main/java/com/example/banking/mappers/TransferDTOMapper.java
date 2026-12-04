package com.example.banking.mappers;


import com.example.banking.entities.Transfer;
import com.example.banking.transaction.dto.TransactionResponseDTO;
import com.example.banking.transfer.dto.TransferResponseDTO;
import org.springframework.stereotype.Component;

@Component
public class TransferDTOMapper {

    public TransferResponseDTO toDTO(Transfer transfer) {
        return new TransferResponseDTO(
                transfer.getId(),
                transfer.getAccount1().getId(),
                transfer.getAccount2().getId(),
                transfer.getAmount(),
                transfer.getNote(),
                transfer.getCreatedAt()


        );
    }
}
