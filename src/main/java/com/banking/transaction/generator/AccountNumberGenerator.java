package com.banking.transaction.generator;

import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Component;

@Component
public class AccountNumberGenerator {

    private final EntityManager entityManager;

    public AccountNumberGenerator(EntityManager entityManager){
        this.entityManager = entityManager;
    }

    public String accNumGenerator(){
        return ((Number) entityManager
                .createNativeQuery("SELECT nextVal('account_number_seq')")
                .getSingleResult())
                .toString();
    }
}
