package com.banking.transaction.mapper;

import com.banking.transaction.dto.AccountResponse;
import com.banking.transaction.dto.CreateAccountRequest;
import com.banking.transaction.entity.Account;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AccountMapper {
    AccountResponse toResponse(Account account);
}
