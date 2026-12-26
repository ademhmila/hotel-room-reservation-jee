package com.hotel.reservation;

import com.hotel.reservation.model.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReservationIntegrationTest {

    private static EntityManagerFactory emf;
    private EntityManager em;
    private Room room;

    @BeforeAll
    static void initFactory() {
        emf = Persistence.createEntityManagerFactory("hotelTestPU");
    }

    @AfterAll
    static void closeFactory() {
        if (emf != null) emf.close();
    }

    @BeforeEach
    void setUp() {
        em = emf.createEntityManager();
        em.getTransaction().begin();

        RoomType type = new RoomType("Deluxe-" + System.nanoTime(), "Test", 2, new BigDecimal("150.00"));
        em.persist(type);

        room = new Room("R-" + System.nanoTime(), 1, type);
        em.persist(room);

        Guest guest = new Guest("Test Guest", "guest@test.com", "123456");
        em.persist(guest);

        // Existing reservation: July 10 to July 15
        Reservation existing = new Reservation();
        existing.setConfirmationCode("HTL-" + System.nanoTime());
        existing.setRoom(room);
        existing.setGuest(guest);
        existing.setCheckInDate(LocalDate.of(2026, 7, 10));
        existing.setCheckOutDate(LocalDate.of(2026, 7, 15));
        existing.setGuestsCount(2);
        existing.setTotalPrice(new BigDecimal("750.00"));
        existing.setStatus(ReservationStatus.CONFIRMED);
        em.persist(existing);

        em.getTransaction().commit();
    }

    @AfterEach
    void tearDown() {
        if (em != null && em.isOpen()) em.close();
    }

    private long countOverlaps(LocalDate checkIn, LocalDate checkOut) {
        return em.createQuery(
                        "SELECT COUNT(res) FROM Reservation res " +
                                "WHERE res.room.id = :roomId " +
                                "AND res.status <> :cancelled " +
                                "AND res.checkInDate < :checkOut " +
                                "AND res.checkOutDate > :checkIn", Long.class)
                .setParameter("roomId", room.getId())
                .setParameter("cancelled", ReservationStatus.CANCELLED)
                .setParameter("checkIn", checkIn)
                .setParameter("checkOut", checkOut)
                .getSingleResult();
    }

    @Test
    void sameDayTurnover_checkoutOn10thOrCheckinOn15th_hasZeroOverlaps() {
        assertEquals(0L, countOverlaps(LocalDate.of(2026, 7, 5), LocalDate.of(2026, 7, 10)));
        assertEquals(0L, countOverlaps(LocalDate.of(2026, 7, 15), LocalDate.of(2026, 7, 18)));
    }

    @Test
    void overlappingAndEnclosingRanges_detectConflict() {
        // Partial overlap
        assertEquals(1L, countOverlaps(LocalDate.of(2026, 7, 12), LocalDate.of(2026, 7, 16)));
        // Range starting before and ending after existing booking
        assertEquals(1L, countOverlaps(LocalDate.of(2026, 7, 8), LocalDate.of(2026, 7, 20)));
    }
}