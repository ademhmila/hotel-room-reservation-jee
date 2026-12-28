package com.hotel.reservation.repository;

import com.hotel.reservation.model.Reclamation;
import com.hotel.reservation.model.ReclamationStatus;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;

@Stateless
public class ReclamationRepository {

    @PersistenceContext(unitName = "hotelPU")
    private EntityManager em;

    public Optional<Reclamation> findById(Long id) {
        return Optional.ofNullable(em.find(Reclamation.class, id));
    }

    public List<Reclamation> findAllDetailed() {
        return em.createQuery(
                        "SELECT rec FROM Reclamation rec " +
                                "JOIN FETCH rec.room JOIN FETCH rec.room.roomType " +
                                "LEFT JOIN FETCH rec.reservation " +
                                "LEFT JOIN FETCH rec.assignedTo " +
                                "ORDER BY rec.createdAt DESC, rec.id DESC", Reclamation.class)
                .getResultList();
    }

    public List<Reclamation> findByStatus(ReclamationStatus status) {
        return em.createQuery(
                        "SELECT rec FROM Reclamation rec " +
                                "JOIN FETCH rec.room JOIN FETCH rec.room.roomType " +
                                "LEFT JOIN FETCH rec.reservation " +
                                "LEFT JOIN FETCH rec.assignedTo " +
                                "WHERE rec.status = :status " +
                                "ORDER BY rec.createdAt DESC", Reclamation.class)
                .setParameter("status", status)
                .getResultList();
    }

    public List<Reclamation> findByReservationCode(String code) {
        return em.createQuery(
                        "SELECT rec FROM Reclamation rec " +
                                "JOIN FETCH rec.room JOIN FETCH rec.room.roomType " +
                                "JOIN FETCH rec.reservation " +
                                "LEFT JOIN FETCH rec.assignedTo " +
                                "WHERE rec.reservation.confirmationCode = :code " +
                                "ORDER BY rec.createdAt DESC", Reclamation.class)
                .setParameter("code", code)
                .getResultList();
    }

    public List<Reclamation> findBySubmittedByUserId(Long userId) {
        return em.createQuery(
                        "SELECT rec FROM Reclamation rec " +
                                "JOIN FETCH rec.room JOIN FETCH rec.room.roomType " +
                                "LEFT JOIN FETCH rec.reservation " +
                                "LEFT JOIN FETCH rec.assignedTo " +
                                "WHERE rec.submittedBy.id = :userId " +
                                "ORDER BY rec.createdAt DESC", Reclamation.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    public long countOpen() {
        return em.createQuery(
                        "SELECT COUNT(rec) FROM Reclamation rec WHERE rec.status <> :resolved", Long.class)
                .setParameter("resolved", ReclamationStatus.RESOLVED)
                .getSingleResult();
    }

    public Reclamation save(Reclamation reclamation) {
        if (reclamation.getId() == null) {
            em.persist(reclamation);
            return reclamation;
        }
        return em.merge(reclamation);
    }
}
