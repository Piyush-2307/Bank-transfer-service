package com.banking.transaction.generator;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.UUID;

@Component
public class TransferReferenceGenerator {

    public String generator(){
        String date = LocalDate.now().toString().replace("-", "");
        String random = UUID.randomUUID().toString().replace("-", "").toUpperCase();
        return "TRF-" + date + "-" + random;
    }

}
