package com.banking.transaction.generator;

import jakarta.persistence.EntityManager;
import org.springframework.jdbc.core.SqlReturnType;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.*;

@Component
public class TransferReferenceGenerator {

    private final EntityManager entityManager;

    public TransferReferenceGenerator(EntityManager entityManager){
        this.entityManager = entityManager;
    }

    public String generator(){
        String date = LocalDate.now().toString().replace("-", "");
        String random = UUID.randomUUID().toString().replace("-", "").toUpperCase();
        return "TRF-" + date + "-" + random;
    }

}
