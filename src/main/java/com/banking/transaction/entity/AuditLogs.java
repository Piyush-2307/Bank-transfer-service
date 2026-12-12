package com.banking.transaction.entity;

import com.banking.transaction.enums.AuditAction;
import com.banking.transaction.enums.AuditStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Getter
@NoArgsConstructor
@Table(name = "audit_log")
public class AuditLogs {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private AuditAction action;

    @Column(name = "reference",length = 100)
    private String reference;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private AuditStatus auditStatus;

    @Column(length = 500)
    private String message;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public AuditLogs(AuditAction action, String reference, AuditStatus auditStatus, String message){
        this.action = action;
        this.reference = reference;
        this.auditStatus = auditStatus;
        this.message = message;
        this.createdAt = Instant.now();
    }
}
