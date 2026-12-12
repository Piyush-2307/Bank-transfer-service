package com.banking.transaction.exception.transfer;

public class TransferNotFoundException extends RuntimeException {
    public TransferNotFoundException(String reference) {
        super("Transfer not found" + reference);
    }
}
