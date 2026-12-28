package com.hotel.reservation.service;

import com.hotel.reservation.model.AuditLog;
import com.hotel.reservation.repository.AuditLogRepository;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;

@Stateless
public class AuditService {

    @Inject
    private AuditLogRepository auditLogRepository;

    @Transactional
    public void record(String actorUsername, String action, String entityType, String entityId, String details) {
        String actor = (actorUsername == null || actorUsername.isBlank()) ? "SYSTEM" : actorUsername;
        auditLogRepository.save(new AuditLog(actor, action, entityType, entityId, details));
    }

    public List<AuditLog> listRecent(int limit) {
        return auditLogRepository.findRecent(limit);
    }
}
