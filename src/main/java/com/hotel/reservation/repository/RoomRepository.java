package com.hotel.reservation.repository;

import com.hotel.reservation.model.HousekeepingStatus;
import com.hotel.reservation.model.ReservationStatus;
import com.hotel.reservation.model.Room;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Stateless
public class RoomRepository {

    @PersistenceContext(unitName = "hotelPU")
    private EntityManager em;

    public Optional<Room> findById(Long id) {
        return Optional.ofNullable(em.find(Room.class, id));
    }

    public Optional<Room> findByIdWithLock(Long id) {
        return Optional.ofNullable(em.find(Room.class, id, LockModeType.PESSIMISTIC_WRITE));
    }

    public Optional<Room> findByRoomNumber(String roomNumber) {
        List<Room> results = em.createQuery(
                        "SELECT r FROM Room r JOIN FETCH r.roomType WHERE r.roomNumber = :roomNumber", Room.class)
                .setParameter("roomNumber", roomNumber)
                .getResultList();
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public List<Room> findAll() {
        return em.createQuery("SELECT r FROM Room r JOIN FETCH r.roomType ORDER BY r.roomNumber ASC", Room.class)
                .getResultList();
    }

    public List<Room> findAvailableRooms(LocalDate checkIn, LocalDate checkOut, int guestsCount) {
        return em.createQuery(
                        "SELECT r FROM Room r JOIN FETCH r.roomType " +
                                "WHERE r.roomType.capacity >= :guestsCount " +
                                "AND r.housekeepingStatus <> :outOfService " +
                                "AND NOT EXISTS (" +
                                "   SELECT res FROM Reservation res " +
                                "   WHERE res.room = r " +
                                "   AND res.status <> :cancelled " +
                                "   AND res.status <> :expired " +
                                "   AND (res.status <> :pendingPayment OR res.expiresAt > :now) " +
                                "   AND res.checkInDate < :checkOut " +
                                "   AND res.checkOutDate > :checkIn" +
                                ") ORDER BY r.roomType.nightlyRate ASC, r.roomNumber ASC", Room.class)
                .setParameter("guestsCount", guestsCount)
                .setParameter("outOfService", HousekeepingStatus.OUT_OF_SERVICE)
                .setParameter("cancelled", ReservationStatus.CANCELLED)
                .setParameter("expired", ReservationStatus.EXPIRED)
                .setParameter("pendingPayment", ReservationStatus.PENDING_PAYMENT)
                .setParameter("now", LocalDateTime.now())
                .setParameter("checkIn", checkIn)
                .setParameter("checkOut", checkOut)
                .getResultList();
    }

    public Room save(Room room) {
        if (room.getId() == null) {
            em.persist(room);
            return room;
        }
        return em.merge(room);
    }
}
