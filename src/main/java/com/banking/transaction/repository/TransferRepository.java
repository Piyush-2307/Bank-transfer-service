package com.banking.transaction.repository;

import com.banking.transaction.entity.Transfer;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TransferRepository extends JpaRepository<Transfer, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM Transfer t WHERE t.transferReference = :transferReference")
    Optional<Transfer> findByTransferReferenceForUpdate(@Param("transferReference") String transferReference);

    Optional<Transfer> findByTransferReference(String reference);
}
