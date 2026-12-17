package com.banking.transaction.exception.idempotency;

public class IdempotencyInProgressException extends RuntimeException {
    public IdempotencyInProgressException() {
        super("Request with this idempotency key is already in process");
    }
}
