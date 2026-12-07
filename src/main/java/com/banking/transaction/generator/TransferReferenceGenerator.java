package com.banking.transaction.generator;

import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class TransferReferenceGenerator {

    private final EntityManager entityManager;

    public TransferReferenceGenerator(EntityManager entityManager){
        this.entityManager = entityManager;
    }

//    public String generator(){
//
//    }

}
