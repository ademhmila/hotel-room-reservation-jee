package com.hotel.reservation.repository;

import com.hotel.reservation.model.Reservation;
import com.hotel.reservation.model.ReservationStatus;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Stateless
public class ReservationRepository {

    @PersistenceContext(unitName = "hotelPU")
    private EntityManager em;

    public Optional<Reservation> findById(Long id) {
        return Optional.ofNullable(em.find(Reservation.class, id));
    }

    public Optional<Reservation> findByConfirmationCode(String code) {
        List<Reservation> results = em.createQuery(
                        "SELECT res FROM Reservation res " +
                                "JOIN FETCH res.room r JOIN FETCH r.roomType JOIN FETCH res.guest " +
                                "WHERE res.confirmationCode = :code", Reservation.class)
                .setParameter("code", code)
                .getResultList();
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public long countOverlapping(Long roomId, LocalDate checkIn, LocalDate checkOut) {
        return em.createQuery(
                        "SELECT COUNT(res) FROM Reservation res " +
                                "WHERE res.room.id = :roomId " +
                                "AND res.status <> :cancelled " +
                                "AND res.checkInDate < :checkOut " +
                                "AND res.checkOutDate > :checkIn", Long.class)
                .setParameter("roomId", roomId)
                .setParameter("cancelled", ReservationStatus.CANCELLED)
                .setParameter("checkIn", checkIn)
                .setParameter("checkOut", checkOut)
                .getSingleResult();
    }

    public List<Reservation> findAllOrderByCheckIn() {
        return em.createQuery(
                        "SELECT res FROM Reservation res " +
                                "JOIN FETCH res.room r JOIN FETCH r.roomType JOIN FETCH res.guest " +
                                "ORDER BY res.checkInDate DESC", Reservation.class)
                .getResultList();
    }

    public Reservation save(Reservation reservation) {
        if (reservation.getId() == null) {
            em.persist(reservation);
            return reservation;
        }
        return em.merge(reservation);
    }
}