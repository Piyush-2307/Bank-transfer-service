package com.banking.transaction.controller;

import com.banking.transaction.dto.transfer.CreateTransferRequest;
import com.banking.transaction.dto.transfer.TransferResponse;
import com.banking.transaction.orchestrator.TransferOrchestrator;
import com.banking.transaction.service.TransferService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transfers")
public class TransferController {

    private final TransferService transferService;
    private final TransferOrchestrator transferOrchestrator;

    public TransferController(TransferService transferService, TransferOrchestrator transferOrchestrator){
        this.transferService = transferService;
        this.transferOrchestrator = transferOrchestrator;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransferResponse createTransfer(@Valid @RequestBody CreateTransferRequest request){
        return transferOrchestrator.createAndExecuteTransfer(request);
    }

    @GetMapping("/{reference}")
    public TransferResponse getTransfers(@PathVariable String reference){
        return transferService.getTransfer(reference);
    }


}
