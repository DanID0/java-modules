package com.example.banking.transfer;

import com.example.banking.entities.Transfer;
import com.example.banking.transfer.dto.CreateTransferDTO;
import com.example.banking.transfer.dto.TransferResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transfer")
@RequiredArgsConstructor
public class TransferController {

    private final TransferService transferService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransferResponseDTO create(@Valid @RequestBody CreateTransferDTO dto) {
        return transferService.create(dto);
    }

}
