package com.banking.transaction.service;

import com.banking.transaction.entity.AuditLogs;
import com.banking.transaction.repository.AuditLogsRepository;
import org.springframework.stereotype.Service;

@Service
public class AuditLogService {

    private final AuditLogsRepository auditLogsRepository;

    public AuditLogService(AuditLogsRepository auditLogsRepository){
        this.auditLogsRepository = auditLogsRepository;
    }

//    public AuditLogs record()

}
