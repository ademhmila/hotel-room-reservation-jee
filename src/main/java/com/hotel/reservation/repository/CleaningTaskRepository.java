package com.hotel.reservation.repository;

import com.hotel.reservation.model.CleaningTask;
import com.hotel.reservation.model.CleaningTaskStatus;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;

@Stateless
public class CleaningTaskRepository {

    @PersistenceContext(unitName = "hotelPU")
    private EntityManager em;

    public Optional<CleaningTask> findById(Long id) {
        return Optional.ofNullable(em.find(CleaningTask.class, id));
    }

    public List<CleaningTask> findActiveTasks() {
        return em.createQuery(
                        "SELECT t FROM CleaningTask t " +
                                "JOIN FETCH t.room JOIN FETCH t.room.roomType " +
                                "LEFT JOIN FETCH t.assignedTo " +
                                "WHERE t.status <> :completed " +
                                "ORDER BY t.createdAt ASC", CleaningTask.class)
                .setParameter("completed", CleaningTaskStatus.COMPLETED)
                .getResultList();
    }

    public List<CleaningTask> findRecentCompleted() {
        return em.createQuery(
                        "SELECT t FROM CleaningTask t " +
                                "JOIN FETCH t.room " +
                                "LEFT JOIN FETCH t.assignedTo " +
                                "WHERE t.status = :completed " +
                                "ORDER BY t.completedAt DESC", CleaningTask.class)
                .setParameter("completed", CleaningTaskStatus.COMPLETED)
                .setMaxResults(15)
                .getResultList();
    }

    public CleaningTask save(CleaningTask task) {
        if (task.getId() == null) {
            em.persist(task);
            return task;
        }
        return em.merge(task);
    }
}
