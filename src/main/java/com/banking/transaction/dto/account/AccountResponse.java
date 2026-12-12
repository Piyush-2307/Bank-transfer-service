package com.banking.transaction.dto.account;

import com.banking.transaction.enums.AccountStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record AccountResponse(

        String accountNumber,
        String ownerName,
        String email,
        BigDecimal balance,
        Instant createdAt,
        AccountStatus accountStatus
) {}
