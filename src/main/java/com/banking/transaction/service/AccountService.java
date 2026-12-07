package com.banking.transaction.service;

import com.banking.transaction.dto.AccountResponse;
import com.banking.transaction.dto.CreateAccountRequest;
import com.banking.transaction.dto.DepositRequest;
import com.banking.transaction.entity.Account;
import com.banking.transaction.generator.AccountNumberGenerator;
import com.banking.transaction.mapper.AccountMapper;
import com.banking.transaction.repository.AccountRepository;
import org.springframework.stereotype.Service;


@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final AccountMapper accountMapper;
    private final AccountNumberGenerator accountNumberGenerator;

    public AccountService(AccountRepository accountRepository, AccountMapper accountMapper, AccountNumberGenerator accountNumberGenerator){
        this.accountRepository = accountRepository;
        this.accountMapper = accountMapper;
        this.accountNumberGenerator = accountNumberGenerator;
    }

    public AccountResponse createAccount(CreateAccountRequest request){
        String accountNumber = String.valueOf(accountNumberGenerator.accNumGenerator());
        Account account = new Account(request.ownerName(), accountNumber, request.email());
        return accountMapper.toResponse(accountRepository.save(account));
    }

    public AccountResponse getAccount(String accountNumber){
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        return accountMapper.toResponse(account);
    }

    public AccountResponse closeAccount(String accountNumber){
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        account.closed();
        return accountMapper.toResponse(account);
    }

    public AccountResponse frozenAccount(String accountNumber){
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        account.frozen();
        return accountMapper.toResponse(account);
    }

    public AccountResponse ActiveAccount(String accountNumber){
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        account.active();
        return accountMapper.toResponse(account);
    }

    public AccountResponse deposit(DepositRequest request, String accountNumber){
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        account.deposit(request.amount());
        return accountMapper.toResponse(accountRepository.save(account));
    }

}
//put this in flyway in the future to generate accNum
//CREATE SEQUENCE account_number_seq
//START WITH 100000000001
//INCREMENT BY 1;