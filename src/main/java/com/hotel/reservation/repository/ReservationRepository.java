package com.hotel.reservation.repository;

import com.hotel.reservation.model.PaymentStatus;
import com.hotel.reservation.model.Reservation;
import com.hotel.reservation.model.ReservationStatus;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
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
                                "JOIN FETCH res.room JOIN FETCH res.room.roomType JOIN FETCH res.guest " +
                                "WHERE res.confirmationCode = :code", Reservation.class)
                .setParameter("code", code)
                .getResultList();
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public long countOverlapping(Long roomId, LocalDate checkIn, LocalDate checkOut) {
        return countOverlappingExcluding(roomId, checkIn, checkOut, -1L);
    }

    public long countOverlappingExcluding(Long roomId, LocalDate checkIn, LocalDate checkOut, Long excludeReservationId) {
        return em.createQuery(
                        "SELECT COUNT(res) FROM Reservation res " +
                                "WHERE res.room.id = :roomId " +
                                "AND res.id <> :excludeId " +
                                "AND res.status <> :cancelled " +
                                "AND res.status <> :expired " +
                                "AND (res.status <> :pendingPayment OR res.expiresAt > :now) " +
                                "AND res.checkInDate < :checkOut " +
                                "AND res.checkOutDate > :checkIn", Long.class)
                .setParameter("roomId", roomId)
                .setParameter("excludeId", excludeReservationId)
                .setParameter("cancelled", ReservationStatus.CANCELLED)
                .setParameter("expired", ReservationStatus.EXPIRED)
                .setParameter("pendingPayment", ReservationStatus.PENDING_PAYMENT)
                .setParameter("now", LocalDateTime.now())
                .setParameter("checkIn", checkIn)
                .setParameter("checkOut", checkOut)
                .getSingleResult();
    }

    public List<Reservation> findAllOrderByCheckIn() {
        return em.createQuery(
                        "SELECT res FROM Reservation res " +
                                "JOIN FETCH res.room JOIN FETCH res.room.roomType JOIN FETCH res.guest " +
                                "ORDER BY res.checkInDate DESC, res.id DESC", Reservation.class)
                .getResultList();
    }

    public List<Reservation> findFiltered(ReservationStatus status, String query) {
        String pattern = (query == null || query.isBlank()) ? null : "%" + query.trim().toLowerCase() + "%";
        return em.createQuery(
                        "SELECT res FROM Reservation res " +
                                "JOIN FETCH res.room JOIN FETCH res.room.roomType JOIN FETCH res.guest " +
                                "WHERE (:status IS NULL OR res.status = :status) " +
                                "AND (:pattern IS NULL OR LOWER(res.confirmationCode) LIKE :pattern " +
                                "     OR LOWER(res.guest.fullName) LIKE :pattern " +
                                "     OR LOWER(res.guest.email) LIKE :pattern " +
                                "     OR LOWER(res.room.roomNumber) LIKE :pattern) " +
                                "ORDER BY res.checkInDate DESC, res.id DESC", Reservation.class)
                .setParameter("status", status)
                .setParameter("pattern", pattern)
                .getResultList();
    }

    public List<Reservation> findByGuestUserId(Long userId) {
        return em.createQuery(
                        "SELECT res FROM Reservation res " +
                                "JOIN FETCH res.room JOIN FETCH res.room.roomType JOIN FETCH res.guest " +
                                "WHERE res.guest.userAccount.id = :userId " +
                                "ORDER BY res.createdAt DESC, res.id DESC", Reservation.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    public List<Reservation> findExpiredPending(LocalDateTime now) {
        return em.createQuery(
                        "SELECT res FROM Reservation res " +
                                "WHERE res.status = :pending AND res.expiresAt <= :now", Reservation.class)
                .setParameter("pending", ReservationStatus.PENDING_PAYMENT)
                .setParameter("now", now)
                .getResultList();
    }

    public BigDecimal sumPaidRevenue() {
        BigDecimal total = em.createQuery(
                        "SELECT COALESCE(SUM(res.totalPrice), 0) FROM Reservation res WHERE res.paymentStatus = :paid",
                        BigDecimal.class)
                .setParameter("paid", PaymentStatus.PAID)
                .getSingleResult();
        return total != null ? total : BigDecimal.ZERO;
    }

    public long countByStatus(ReservationStatus status) {
        return em.createQuery(
                        "SELECT COUNT(res) FROM Reservation res WHERE res.status = :status", Long.class)
                .setParameter("status", status)
                .getSingleResult();
    }

    public Reservation save(Reservation reservation) {
        if (reservation.getId() == null) {
            em.persist(reservation);
            return reservation;
        }
        return em.merge(reservation);
    }
}
