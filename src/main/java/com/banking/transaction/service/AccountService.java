package com.banking.transaction.service;

import com.banking.transaction.dto.account.AccountResponse;
import com.banking.transaction.dto.account.CreateAccountRequest;
import com.banking.transaction.dto.account.DepositRequest;
import com.banking.transaction.entity.Account;
import com.banking.transaction.exception.account.AccountNotFoundException;
import com.banking.transaction.generator.AccountNumberGenerator;
import com.banking.transaction.mapper.AccountMapper;
import com.banking.transaction.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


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

    @Transactional
    public AccountResponse createAccount(CreateAccountRequest request){
        String accountNumber = String.valueOf(accountNumberGenerator.accNumGenerator());
        Account account = new Account(request.ownerName(), accountNumber, request.email());
        return accountMapper.toResponse(accountRepository.save(account));
    }

    public AccountResponse getAccount(String accountNumber){
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Account not found"));
        return accountMapper.toResponse(account);
    }

    @Transactional
    public AccountResponse closeAccount(String accountNumber){
        Account account = accountRepository.findByAccountNumberForUpdate(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Account not found"));
        account.closed();
        return accountMapper.toResponse(account);
    }

    @Transactional
    public AccountResponse frozeAccount(String accountNumber){
        Account account = accountRepository.findByAccountNumberForUpdate(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Account not found"));
        account.frozen();
        return accountMapper.toResponse(account);
    }

    @Transactional
    public AccountResponse activeAccount(String accountNumber){
        Account account = accountRepository.findByAccountNumberForUpdate(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Account not found"));
        account.active();
        return accountMapper.toResponse(account);
    }

    @Transactional
    public AccountResponse deposit(DepositRequest request, String accountNumber){
        Account account = accountRepository.findByAccountNumberForUpdate(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Account not found"));
        account.deposit(request.amount());
        return accountMapper.toResponse(account);
    }

}
