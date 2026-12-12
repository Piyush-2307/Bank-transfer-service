package com.banking.transaction.dto.transfer;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateTransferRequest(

        @NotBlank(message = "Source account number is required")
        String sourceAccount,

        @NotBlank(message = "Destination account number is required")
        String destinationAccount,

        @NotNull
        @Digits(integer = 17, fraction = 2, message = "Amount must have at most 2 decimal places")
        BigDecimal amount
) {
}
