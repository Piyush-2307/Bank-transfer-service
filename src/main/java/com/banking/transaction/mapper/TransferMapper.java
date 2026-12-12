package com.banking.transaction.mapper;

import com.banking.transaction.dto.transfer.TransferResponse;
import com.banking.transaction.entity.Transfer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface TransferMapper {
    @Mapping(source = "sourceAccount.accountNumber", target = "sourceAccount")
    @Mapping(source = "destinationAccount.accountNumber", target = "destinationAccount")
    TransferResponse toResponse(Transfer transfer);
}
