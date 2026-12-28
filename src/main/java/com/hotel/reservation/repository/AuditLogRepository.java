package com.hotel.reservation.repository;

import com.hotel.reservation.model.AuditLog;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;

@Stateless
public class AuditLogRepository {

    @PersistenceContext(unitName = "hotelPU")
    private EntityManager em;

    public List<AuditLog> findRecent(int limit) {
        return em.createQuery("SELECT a FROM AuditLog a ORDER BY a.createdAt DESC, a.id DESC", AuditLog.class)
                .setMaxResults(limit)
                .getResultList();
    }

    public AuditLog save(AuditLog log) {
        if (log.getId() == null) {
            em.persist(log);
            return log;
        }
        return em.merge(log);
    }
}
