package com.banking.transaction.service;

import com.banking.transaction.generator.TransferReferenceGenerator;
import com.banking.transaction.repository.TransferRepository;
import org.springframework.stereotype.Service;

@Service
public class TransferService {

    private final TransferRepository transferRepository;
    private final TransferMapper transferMapper;
    private final TransferReferenceGenerator reference;

    public TransferService(TransferRepository transferRepository, TransferMapper transferMapper, TransferReferenceGenerator reference){
        this.transferRepository = transferRepository;
        this,transferMapper = transferMapper;
        this.reference = reference;
    }


}
