package com.hotel.reservation.repository;

import com.hotel.reservation.model.Payment;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;

@Stateless
public class PaymentRepository {

    @PersistenceContext(unitName = "hotelPU")
    private EntityManager em;

    public Optional<Payment> findByReservationId(Long reservationId) {
        List<Payment> results = em.createQuery(
                        "SELECT p FROM Payment p JOIN FETCH p.reservation WHERE p.reservation.id = :resId", Payment.class)
                .setParameter("resId", reservationId)
                .getResultList();
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public List<Payment> findAllOrderByPaidAtDesc() {
        return em.createQuery(
                        "SELECT p FROM Payment p JOIN FETCH p.reservation JOIN FETCH p.reservation.guest " +
                                "ORDER BY p.paidAt DESC", Payment.class)
                .getResultList();
    }

    public Payment save(Payment payment) {
        if (payment.getId() == null) {
            em.persist(payment);
            return payment;
        }
        return em.merge(payment);
    }
}
