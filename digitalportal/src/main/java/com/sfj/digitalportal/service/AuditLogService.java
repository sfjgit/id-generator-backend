package com.sfj.digitalportal.service;

import com.sfj.digitalportal.entity.AuditLog;
import com.sfj.digitalportal.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLog recordAction(AuditLog auditLog) {
        return auditLogRepository.save(auditLog);
    }
}
