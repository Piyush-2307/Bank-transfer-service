package com.banking.transaction.dto.transfer;

import com.banking.transaction.enums.TransferStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record TransferResponse(
        String transferReference,
        String sourceAccount,
        String destinationAccount,
        BigDecimal amount,
        TransferStatus transferStatus,
        Instant createdAt,
        Instant updatedAt
) {
}
