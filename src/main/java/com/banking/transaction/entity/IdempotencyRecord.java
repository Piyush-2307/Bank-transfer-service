package com.banking.transaction.entity;

import com.banking.transaction.enums.IdempotencyStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;


@Entity
@Getter
@NoArgsConstructor
@Table(name = "idempotency_record")
public class IdempotencyRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "idempotency_key", nullable = false, unique = true, length = 100)
    private String idempotencyKey;

    @Column(name = "request_fingerprint", nullable = false, length = 64)
    private String requestFingerPrint;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private IdempotencyStatus status;

    @Column(name = "transfer_reference", length = 100)
    private String transferReference;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public IdempotencyRecord(String idempotencyKey, String requestFingerPrint){
        this.idempotencyKey = idempotencyKey;
        this.requestFingerPrint = requestFingerPrint;
        this.status = IdempotencyStatus.PROCESSING;
        this.createdAt = Instant.now();
        this.updatedAt = createdAt;
    }

    public void attachTransfer(String transferReference){
        if (status != IdempotencyStatus.PROCESSING){
            throw new IllegalStateException("Only processing idempotency record can be complete");
        }

        if (transferReference == null || transferReference.isBlank()){
            throw new IllegalArgumentException("Transfer reference is required");
        }

        if (this.transferReference != null){
            throw new IllegalStateException("Transfer reference is already attached");
        }

        this.transferReference = transferReference;
        this.updatedAt = Instant.now();
    }

    public void complete(){
        if (status != IdempotencyStatus.PROCESSING){
            throw new IllegalStateException("Only processing idempotency record can be complete");
        }

        if (transferReference == null) {
            throw new IllegalStateException(
                    "Cannot complete without a transfer reference"
            );
        }

        this.status = IdempotencyStatus.COMPLETED;
        this.updatedAt = Instant.now();
    }

    public void failed(){
        if (status != IdempotencyStatus.PROCESSING){
            throw new IllegalStateException("Only processing idempotency record can be failed");
        }
        this.status = IdempotencyStatus.FAILED;
        this.updatedAt = Instant.now();
    }
}
