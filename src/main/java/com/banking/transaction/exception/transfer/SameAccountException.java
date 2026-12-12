package com.banking.transaction.exception.transfer;

public class SameAccountException extends RuntimeException {
    public SameAccountException() {
        super("Both source and destination accounts are same");
    }
}
