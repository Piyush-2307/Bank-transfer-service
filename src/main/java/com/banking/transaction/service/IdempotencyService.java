package com.banking.transaction.service;

import com.banking.transaction.entity.IdempotencyRecord;
import com.banking.transaction.repository.IdempotencyRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class IdempotencyService {

    private final IdempotencyRecordRepository idempotencyRecordRepository;

    public IdempotencyService(IdempotencyRecordRepository idempotencyRecordRepository){
        this.idempotencyRecordRepository = idempotencyRecordRepository;
    }

    public void createRecord(String idempotencyKey, String requestFingerprint){

         idempotencyRecordRepository
                .save(new IdempotencyRecord(
                        idempotencyKey,
                        requestFingerprint
                ));
    }

    @Transactional(readOnly = true)
    public Optional<IdempotencyRecord> findIdempotencyRecord(String idempotencyKey){
         return idempotencyRecordRepository.findByIdempotencyKey(idempotencyKey);
    }

    @Transactional
    public void completeIdempotencyKey(String idempotencyKey){
        IdempotencyRecord idempotencyRecord = idempotencyRecordRepository.findByIdempotencyKey(idempotencyKey)
                .orElseThrow(() -> new IllegalStateException("Idempotency record not found"));

        idempotencyRecord.complete();
    }

    @Transactional
    public void failedIdempotencyKey(String idempotencyKey){
        IdempotencyRecord idempotencyRecord = idempotencyRecordRepository.findByIdempotencyKey(idempotencyKey)
                .orElseThrow(() -> new IllegalStateException("Idempotency record not found"));

        idempotencyRecord.failed();
    }
}
