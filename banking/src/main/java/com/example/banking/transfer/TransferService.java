package com.example.banking.transfer;

import com.example.banking.account.AccountService;
import com.example.banking.entities.Account;
import com.example.banking.entities.Transfer;
import com.example.banking.mappers.TransferDTOMapper;
import com.example.banking.transaction.TransactionService;
import com.example.banking.transfer.dto.CreateTransferDTO;
import com.example.banking.transfer.dto.TransferResponseDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransferService {
    private final AccountService accountService;
    private final TransactionService transactionService;
    private final TransferDTOMapper transferDTOMapper;
    private final List<Transfer> transfers = new ArrayList<>();
    private int nextId = 1;

    public TransferResponseDTO create(CreateTransferDTO createTransferDTO) {
        Account recAcc = accountService.findById(createTransferDTO.getRecAccountId());
        Account sendAcc = accountService.findById(createTransferDTO.getSendAccountId());
        if (recAcc.getId() == sendAcc.getId()) {
            log.warn("Transfers between same account is impossible");
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Transfer between 2 of the same account is impossible"
            );

        }
        transactionService.withdraw(sendAcc, createTransferDTO.getAmount());
        transactionService.deposit(recAcc, createTransferDTO.getAmount());
        int id = nextId++;
        Transfer transfer = new Transfer(id, sendAcc, recAcc, createTransferDTO.getAmount(), LocalDateTime.now(), createTransferDTO.getNote());
        transfers.add(transfer);
        log.info("Transfer {} completed from account {} to account {}",
                id, sendAcc.getId(), recAcc.getId());
        return transferDTOMapper.toDTO(transfer);
    }
}
