package com.banking.transaction.service;

import com.banking.transaction.dto.transfer.CreateTransferRequest;
import com.banking.transaction.dto.transfer.TransferResponse;
import com.banking.transaction.entity.Account;
import com.banking.transaction.entity.IdempotencyRecord;
import com.banking.transaction.entity.LedgerEntry;
import com.banking.transaction.entity.Transfer;
import com.banking.transaction.enums.AccountStatus;
import com.banking.transaction.enums.LedgerEntryType;
import com.banking.transaction.enums.TransferStatus;
import com.banking.transaction.exception.account.AccountNotFoundException;
import com.banking.transaction.exception.account.InactiveAccountException;
import com.banking.transaction.exception.transfer.InvalidTransferStatusException;
import com.banking.transaction.exception.transfer.SameAccountException;
import com.banking.transaction.exception.transfer.TransferExecutionException;
import com.banking.transaction.exception.transfer.TransferNotFoundException;
import com.banking.transaction.generator.RequestFingerprintGenerator;
import com.banking.transaction.generator.TransferReferenceGenerator;
import com.banking.transaction.mapper.TransferMapper;
import com.banking.transaction.repository.AccountRepository;
import com.banking.transaction.repository.IdempotencyRecordRepository;
import com.banking.transaction.repository.LedgerEntryRepository;
import com.banking.transaction.repository.TransferRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransferService {

    private final TransferRepository transferRepository;
    private final TransferMapper transferMapper;
    private final TransferReferenceGenerator referenceGenerator;
    private final AccountRepository accountRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    private final IdempotencyRecordRepository recordRepository;



    public TransferService(TransferRepository transferRepository, TransferMapper transferMapper, TransferReferenceGenerator referenceGenerator, AccountRepository accountRepository, LedgerEntryRepository ledgerEntryRepository, IdempotencyRecordRepository recordRepository){
        this.transferRepository = transferRepository;
        this.transferMapper = transferMapper;
        this.referenceGenerator = referenceGenerator;
        this.accountRepository = accountRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
        this.recordRepository = recordRepository;
    }

    @Transactional
    public TransferResponse createTransfer(String idempotencyKey ,CreateTransferRequest request){

        IdempotencyRecord idempotencyRecord = recordRepository.findByIdempotencyKey(idempotencyKey)
                .orElseThrow(() -> new IllegalStateException("Idempotency record not found"));

        if (request.sourceAccount().equals(request.destinationAccount())){
            throw new SameAccountException();
        }

        Account sourceAccount = accountRepository.findByAccountNumberForUpdate(request.sourceAccount())
                .orElseThrow(() -> new AccountNotFoundException("Source account not found"));
        Account destinationAccount = accountRepository.findByAccountNumber(request.destinationAccount())
                .orElseThrow(() -> new AccountNotFoundException("Destination account not found"));

        if (sourceAccount.getAccountStatus() != AccountStatus.ACTIVE){
            throw new InactiveAccountException("Source", request.sourceAccount());
        }

        if (destinationAccount.getAccountStatus() != AccountStatus.ACTIVE){
            throw new InactiveAccountException("destination", request.destinationAccount());
        }

        sourceAccount.reserve(request.amount());

        String reference = referenceGenerator.generator();

        Transfer transfer = new Transfer(reference, sourceAccount, destinationAccount, request.amount());

        idempotencyRecord.attachTransfer(transfer.getTransferReference());

        return transferMapper.toResponse(transferRepository.save(transfer));
    }

    @Transactional
    public TransferResponse executeTransfer(String reference){
        Transfer transfer = transferRepository.findByTransferReferenceForUpdate(reference)
                .orElseThrow(() -> new TransferNotFoundException(reference));

        Long sourceId = transfer.getSourceAccount().getId();
        Long destinationId = transfer.getDestinationAccount().getId();

        Long firstAccountId = Math.min(sourceId, destinationId);
        Long secondAccountId = Math.max(sourceId, destinationId);

        if (transfer.getTransferStatus() != TransferStatus.PENDING){
            throw new InvalidTransferStatusException("Transfer must be PENDING to be executed");
        }

        Account firstAccount = accountRepository.findByIdForUpdate(firstAccountId)
                .orElseThrow(() -> new AccountNotFoundException("Account id not found"));
        Account secondAccount = accountRepository.findByIdForUpdate(secondAccountId)
                .orElseThrow(() -> new AccountNotFoundException("Account id not found"));

        Account sourceAccount;
        Account destinationAccount;

        if (firstAccount.getId().equals(sourceId)){
            sourceAccount = firstAccount;
            destinationAccount = secondAccount;
        }
        else {
            sourceAccount = secondAccount;
            destinationAccount = firstAccount;
        }

        if (sourceAccount.getAccountStatus() != AccountStatus.ACTIVE){
            throw new TransferExecutionException("Source account must be active");
        }
        if (destinationAccount.getAccountStatus() != AccountStatus.ACTIVE){
            throw new TransferExecutionException("Destination account must be active");
        }

        try {
            Thread.sleep(10000);
        }catch (InterruptedException e){
            Thread.currentThread().interrupt();
        }

        sourceAccount.settleDebit(transfer.getAmount());
        destinationAccount.settleCredit(transfer.getAmount());

        LedgerEntry ledgerEntryDebit = new LedgerEntry(transfer, sourceAccount, LedgerEntryType.DEBIT, transfer.getAmount());
        LedgerEntry ledgerEntryCredit = new LedgerEntry(transfer, destinationAccount, LedgerEntryType.CREDIT, transfer.getAmount());

        ledgerEntryRepository.save(ledgerEntryDebit);
        ledgerEntryRepository.save(ledgerEntryCredit);

        transfer.completed();

        return transferMapper.toResponse(transfer);
    }

    @Transactional
    public TransferResponse failTransfer(String reference){
        Transfer transfer = transferRepository.findByTransferReferenceForUpdate(reference)
                .orElseThrow(() -> new TransferNotFoundException(reference));

        if (transfer.getTransferStatus() != TransferStatus.PENDING){
            throw new InvalidTransferStatusException("Transfer must be PENDING to be failed");
        }

        Account sourceAccount = accountRepository.findByIdForUpdate(transfer.getSourceAccount().getId())
                .orElseThrow(()-> new AccountNotFoundException("Account not found to fail the transfer"));

        sourceAccount.releaseReservation(transfer.getAmount());

        transfer.failed();

        return transferMapper.toResponse(transfer);
    }

    @Transactional(readOnly = true)
    public TransferResponse getTransfer(String reference){
        Transfer transfer = transferRepository.findByTransferReference(reference)
                .orElseThrow(() -> new TransferNotFoundException(reference));
        return transferMapper.toResponse(transfer);
    }
}
