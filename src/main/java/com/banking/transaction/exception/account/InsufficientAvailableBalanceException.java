package com.banking.transaction.exception.account;

public class InsufficientAvailableBalanceException extends RuntimeException {
    public InsufficientAvailableBalanceException() {
        super("Insufficient balance");
    }
}
