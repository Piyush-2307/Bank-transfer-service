package com.banking.transaction.exception.account;

public class InsufficientReservedBalanceException extends RuntimeException {
    public InsufficientReservedBalanceException() {
        super("Insufficient reserved balance for settlement");
    }
}
