package com.banking.transaction.orchestrator;

import com.banking.transaction.exception.transfer.TransferExecutionException;
import com.banking.transaction.dto.transfer.CreateTransferRequest;
import com.banking.transaction.dto.transfer.TransferResponse;
import com.banking.transaction.service.TransferService;
import org.springframework.stereotype.Service;

@Service
public class TransferOrchestrator {

    private final TransferService transferService;

    public TransferOrchestrator(TransferService transferService){
        this.transferService = transferService;
    }

    public TransferResponse createAndExecuteTransfer(CreateTransferRequest request){
        TransferResponse transfer = transferService.createTransfer(request);

        try {
            return transferService.executeTransfer(transfer.transferReference());
        }
        catch (TransferExecutionException ex){
            return transferService.failTransfer(transfer.transferReference());
        }
    }
}
