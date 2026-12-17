package com.banking.transaction.orchestrator;

import com.banking.transaction.entity.IdempotencyRecord;
import com.banking.transaction.enums.IdempotencyStatus;
import com.banking.transaction.enums.TransferStatus;
import com.banking.transaction.exception.idempotency.IdempotencyConflictException;
import com.banking.transaction.exception.idempotency.IdempotencyInProgressException;
import com.banking.transaction.exception.transfer.TransferExecutionException;
import com.banking.transaction.dto.transfer.CreateTransferRequest;
import com.banking.transaction.dto.transfer.TransferResponse;
import com.banking.transaction.generator.RequestFingerprintGenerator;
import com.banking.transaction.service.IdempotencyService;
import com.banking.transaction.service.TransferService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.IllegalFormatCodePointException;

@Service
public class TransferOrchestrator {

    private final TransferService transferService;
    private final IdempotencyService idempotencyService;
    private final RequestFingerprintGenerator fingerprintGenerator;

    public TransferOrchestrator(TransferService transferService, IdempotencyService idempotencyService, RequestFingerprintGenerator fingerprintGenerator){
        this.transferService = transferService;
        this.idempotencyService = idempotencyService;
        this.fingerprintGenerator = fingerprintGenerator;

    }

    public TransferResponse createAndExecuteTransfer(String idempotencyKey, CreateTransferRequest request){

        String requestFingerprint = fingerprintGenerator.generator(request);

        try {

            idempotencyService.createRecord(idempotencyKey, requestFingerprint);

        }catch (DataIntegrityViolationException e){

            IdempotencyRecord existing = idempotencyService.findIdempotencyRecord(idempotencyKey)
                    .orElseThrow(() -> new IllegalStateException("Idempotency record disappeared"));

            if (!existing.getRequestFingerPrint().equals(requestFingerprint)) {
                throw new IdempotencyConflictException("Idempotency key was already used with a different request");
            }

            if (existing.getStatus() == IdempotencyStatus.PROCESSING) {

                if (existing.getTransferReference() == null){
                    throw new IdempotencyInProgressException();
                }

                TransferResponse transfer = transferService.getTransfer(existing.getTransferReference());

                if (transfer.transferStatus() == TransferStatus.COMPLETED){
                    idempotencyService.completeIdempotencyKey(idempotencyKey);
                    return transfer;
                }

                if (transfer.transferStatus() == TransferStatus.FAILED){
                    idempotencyService.failedIdempotencyKey(idempotencyKey);
                    return transfer;
                }

                    throw new IdempotencyInProgressException();
            }

            if (existing.getStatus() == IdempotencyStatus.COMPLETED){
                String reference = existing.getTransferReference();
                return transferService.getTransfer(reference);
            }
            if (existing.getStatus() == IdempotencyStatus.FAILED){
                String reference = existing.getTransferReference();
                return transferService.getTransfer(reference);
            }

            throw new IllegalStateException("Unhandled idempotency status : " + existing.getStatus());
        }

        TransferResponse transfer = transferService.createTransfer(idempotencyKey ,request);

        try {
            TransferResponse response = transferService.executeTransfer(transfer.transferReference());

            idempotencyService.completeIdempotencyKey(idempotencyKey);

            return response;
        }
        catch (TransferExecutionException ex){
            TransferResponse response = transferService.failTransfer(transfer.transferReference());

            idempotencyService.failedIdempotencyKey(idempotencyKey);

            return response;

        }
    }
}
