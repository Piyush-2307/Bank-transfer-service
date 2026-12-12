package com.banking.transaction.entity;

import com.banking.transaction.enums.AccountStatus;
import com.banking.transaction.exception.account.InsufficientAvailableBalanceException;
import com.banking.transaction.exception.account.InsufficientReservedBalanceException;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Getter
@NoArgsConstructor
@Table(name = "account")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "account_id")
    private Long id;

    @Column(name = "owner_name", nullable = false, length = 150)
    private String ownerName;

    @Column(name = "account_number", unique = true, nullable = false, length = 50)
    private String accountNumber;

    @Column(name = "email", unique = true, nullable = false, length = 255)
    private String email;

    @Column(name = "balance", nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    @Column(name = "reserved_balance", nullable = false, precision = 19, scale = 2)
    private BigDecimal reserveBalance;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private AccountStatus accountStatus;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Account(String ownerName, String accountNumber, String email) {
        this.ownerName = ownerName;
        this.accountNumber = accountNumber;
        this.email = email;
        this.balance = BigDecimal.ZERO;
        this.reserveBalance = BigDecimal.ZERO;
        this.accountStatus = AccountStatus.ACTIVE;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public void active() {
        if (accountStatus == AccountStatus.ACTIVE) {
            throw new RuntimeException("Account is alredy active");
        }
        if (accountStatus == AccountStatus.CLOSED) {
            throw new RuntimeException("Closed account cannot be activated");
        }
        accountStatus = AccountStatus.ACTIVE;
        updatedAt = Instant.now();
    }

    public void frozen() {
        if (accountStatus == AccountStatus.CLOSED) {
            throw new RuntimeException("Closed account cannot be frozen");
        }
        if (accountStatus == AccountStatus.FROZEN) {
            throw new RuntimeException("Account is already frozen");
        }
        accountStatus = AccountStatus.FROZEN;
        updatedAt = Instant.now();
    }

    public void closed() {
        if (accountStatus == AccountStatus.CLOSED) {
            throw new RuntimeException("Account is already closed");
        }
        if(balance == null || balance.compareTo(BigDecimal.ZERO) <= 0){
            accountStatus = AccountStatus.CLOSED;
        }
        updatedAt = Instant.now();
    }

    public void deposit(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Deposit amount must be positive"
            );
        }

        if (amount.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException(
                    "Amount cannot exceed two decimal places"
            );
        }
        if (accountStatus != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Only active account can receive deposits");
        }

        balance = balance.add(amount);
        updatedAt = Instant.now();
    }

    public void reserve(BigDecimal amount) {
        if (accountStatus != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Only active account can receive deposits");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount should be more than 0");
        }
        if (reserveBalance.add(amount).compareTo(balance) > 0) {
            throw new InsufficientAvailableBalanceException();
        }
        reserveBalance = reserveBalance.add(amount);
        updatedAt = Instant.now();
    }

    public void settleDebit(BigDecimal amount) {
        if (accountStatus != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Only active account can receive deposits");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        if (amount.compareTo(reserveBalance) > 0) {
            throw new InsufficientReservedBalanceException();
        }
        reserveBalance = reserveBalance.subtract(amount);
        balance = balance.subtract(amount);
        updatedAt = Instant.now();
    }

    public void settleCredit(BigDecimal amount){
        if (accountStatus != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Only active account can receive deposits");
        }
        if( amount == null || amount.compareTo(BigDecimal.ZERO) <= 0){
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        balance = balance.add(amount);
        updatedAt = Instant.now();
    }

    public void releaseReservation(BigDecimal amount){
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        if(amount.compareTo(reserveBalance) > 0){
            throw new InsufficientReservedBalanceException();
        }
        reserveBalance = reserveBalance.subtract(amount);
        updatedAt = Instant.now();
    }
}
