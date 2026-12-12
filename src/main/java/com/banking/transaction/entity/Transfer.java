package com.banking.transaction.entity;

import com.banking.transaction.enums.TransferStatus;
import com.banking.transaction.exception.transfer.InvalidTransferStatusException;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Getter
@NoArgsConstructor
@Table(name = "transfer")
public class Transfer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "transfer_id", nullable = false)
    private Long transferId;

    @Column(name = "transfer_reference", nullable = false, unique = true, length = 100)
    private String transferReference;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "source_account_id", nullable = false)
    private Account sourceAccount;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "destination_account_id", nullable = false)
    private Account destinationAccount;

    @DecimalMin(value = "0.01")
    @Column(name = "amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private TransferStatus transferStatus;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Transfer(String transferReference, Account sourceAccount, Account destinationAccount, BigDecimal amount) {
        this.transferReference = transferReference;
        this.sourceAccount = sourceAccount;
        this.destinationAccount = destinationAccount;
        this.amount = amount;
        this.transferStatus = TransferStatus.PENDING;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public void completed(){
        if (transferStatus != TransferStatus.PENDING){
            throw new InvalidTransferStatusException("Only pending transfers can be completed");
        }
        transferStatus = TransferStatus.COMPLETED;
        updatedAt = Instant.now();
    }

    public void failed(){
        if (transferStatus != TransferStatus.PENDING){
            throw new InvalidTransferStatusException("Only pending transfers can be failed");
        }
        transferStatus = TransferStatus.FAILED;
        updatedAt = Instant.now();
    }
}
