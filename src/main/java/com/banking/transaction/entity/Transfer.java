package com.banking.transaction.entity;

import com.banking.transaction.enums.TransferStatus;
import com.banking.transaction.exception.transfer.InvalidTransferStatusException;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import lombok.Getter;
import lombok.NoArgsConstructor;

import javax.print.attribute.standard.MediaSize;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Getter
@NoArgsConstructor
@Table(name = "transfers")
public class Transfer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "transfer_id", nullable = false)
    private Long transferId;

    @Column(name = "transfer_reference", nullable = false, unique = true, length = 100)
    private String transferReference;

    @ManyToOne
    @JoinColumn(name = "source_account_id", nullable = false)
    private Account sourceAccount;

    @ManyToOne
    @JoinColumn(name = "destination_account_id", nullable = false)
    private Account destinationAccount;

    @DecimalMin(value = "0.01")
    @Column(name = "amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private TransferStatus transferStatus;

    @Column(name = "created_at", nullable = false)
    private Instant created_At;

    @Column(name = "updated_at", nullable = false)
    private Instant updated_At;

    public Transfer(String transferReference, Account sourceAccount, Account destinationAccount, BigDecimal amount) {
        this.transferReference = transferReference;
        this.sourceAccount = sourceAccount;
        this.destinationAccount = destinationAccount;
        this.amount = amount;
        this.transferStatus = TransferStatus.PENDING;
        this.created_At = Instant.now();
        this.updated_At = this.created_At;
    }

    public void completed(){
        if (transferStatus != TransferStatus.PENDING){
            throw new InvalidTransferStatusException("Only pending transfers can be completed");
        }
        transferStatus = TransferStatus.COMPLETED;
        updated_At = Instant.now();
    }

    public void failed(){
        if (transferStatus != TransferStatus.PENDING){
            throw new InvalidTransferStatusException("Only pending transfers can be failed");
        }
        transferStatus = TransferStatus.FAILED;
        updated_At = Instant.now();
    }
}
