package com.hotel.reservation.repository;

import com.hotel.reservation.model.Review;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;

@Stateless
public class ReviewRepository {

    @PersistenceContext(unitName = "hotelPU")
    private EntityManager em;

    public Optional<Review> findById(Long id) {
        return Optional.ofNullable(em.find(Review.class, id));
    }

    public Optional<Review> findByReservationId(Long reservationId) {
        List<Review> results = em.createQuery(
                        "SELECT rv FROM Review rv WHERE rv.reservation.id = :resId", Review.class)
                .setParameter("resId", reservationId)
                .getResultList();
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public List<Review> findApprovedDetailed() {
        return em.createQuery(
                        "SELECT rv FROM Review rv " +
                                "JOIN FETCH rv.reservation JOIN FETCH rv.reservation.guest " +
                                "JOIN FETCH rv.reservation.room JOIN FETCH rv.reservation.room.roomType " +
                                "WHERE rv.approved = true ORDER BY rv.createdAt DESC", Review.class)
                .getResultList();
    }

    public List<Review> findAllDetailed() {
        return em.createQuery(
                        "SELECT rv FROM Review rv " +
                                "JOIN FETCH rv.reservation JOIN FETCH rv.reservation.guest " +
                                "JOIN FETCH rv.reservation.room JOIN FETCH rv.reservation.room.roomType " +
                                "ORDER BY rv.createdAt DESC", Review.class)
                .getResultList();
    }

    public Review save(Review review) {
        if (review.getId() == null) {
            em.persist(review);
            return review;
        }
        return em.merge(review);
    }
}
