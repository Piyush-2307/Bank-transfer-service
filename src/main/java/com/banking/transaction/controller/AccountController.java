package com.banking.transaction.controller;

import com.banking.transaction.dto.account.AccountResponse;
import com.banking.transaction.dto.account.CreateAccountRequest;
import com.banking.transaction.dto.account.DepositRequest;
import com.banking.transaction.service.AccountService;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService){
        this.accountService = accountService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse createAccount(@Valid @RequestBody CreateAccountRequest request){
        return accountService.createAccount(request);
    }

    @GetMapping("/{accountNumber}")
    public AccountResponse getAccount(@PathVariable String accountNumber){
        return accountService.getAccount(accountNumber);
    }

    @PatchMapping("/{accountNumber}/freeze")
    public AccountResponse frozeAccount(@PathVariable String accountNumber){
        return accountService.frozeAccount(accountNumber);
    }
    @PatchMapping("/{accountNumber}/close")
    public AccountResponse closeAccount(@PathVariable String accountNumber){
        return accountService.closeAccount(accountNumber);
    }
    @PatchMapping("/{accountNumber}/activate")
    public AccountResponse activeAccount(@PathVariable String accountNumber){
        return accountService.activeAccount(accountNumber);
    }

    @PostMapping("/{accountNumber}/deposit")
    public AccountResponse deposit(@Valid @RequestBody DepositRequest request, @PathVariable String accountNumber){
        return accountService.deposit(request, accountNumber);
    }
}
