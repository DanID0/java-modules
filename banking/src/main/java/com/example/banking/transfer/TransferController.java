package com.example.banking.transfer;

import com.example.banking.entities.Transaction;
import com.example.banking.transfer.dto.CreateTransferDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/transfer")
@RequiredArgsConstructor
public class TransferController {
    private final TransferService transferService;

    @PostMapping
    public Transaction create(@Valid @RequestBody CreateTransferDTO dto) {
        return transferService.create(dto);
    }

}
