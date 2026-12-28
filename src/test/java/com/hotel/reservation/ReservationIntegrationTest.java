package com.hotel.reservation;

import com.hotel.reservation.model.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.LockModeType;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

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
                                "AND res.status <> :expired " +
                                "AND (res.status <> :pending OR res.expiresAt > :now) " +
                                "AND res.checkInDate < :checkOut " +
                                "AND res.checkOutDate > :checkIn", Long.class)
                .setParameter("roomId", room.getId())
                .setParameter("cancelled", ReservationStatus.CANCELLED)
                .setParameter("expired", ReservationStatus.EXPIRED)
                .setParameter("pending", ReservationStatus.PENDING_PAYMENT)
                .setParameter("now", LocalDateTime.now())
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
        assertEquals(1L, countOverlaps(LocalDate.of(2026, 7, 12), LocalDate.of(2026, 7, 16)));
        assertEquals(1L, countOverlaps(LocalDate.of(2026, 7, 8), LocalDate.of(2026, 7, 20)));
    }

    @Test
    void fullyBookedRange_availabilitySearchReturnsEmptyList() {
        List<Room> freeDuringBookedRange = em.createQuery(
                        "SELECT r FROM Room r JOIN FETCH r.roomType " +
                                "WHERE r.id = :roomId " +
                                "AND r.roomType.capacity >= :guestsCount " +
                                "AND r.housekeepingStatus <> :outOfService " +
                                "AND NOT EXISTS (" +
                                "   SELECT res FROM Reservation res " +
                                "   WHERE res.room = r " +
                                "   AND res.status <> :cancelled " +
                                "   AND res.status <> :expired " +
                                "   AND (res.status <> :pendingPayment OR res.expiresAt > :now) " +
                                "   AND res.checkInDate < :checkOut " +
                                "   AND res.checkOutDate > :checkIn" +
                                ")", Room.class)
                .setParameter("roomId", room.getId())
                .setParameter("guestsCount", 2)
                .setParameter("outOfService", HousekeepingStatus.OUT_OF_SERVICE)
                .setParameter("cancelled", ReservationStatus.CANCELLED)
                .setParameter("expired", ReservationStatus.EXPIRED)
                .setParameter("pendingPayment", ReservationStatus.PENDING_PAYMENT)
                .setParameter("now", LocalDateTime.now())
                .setParameter("checkIn", LocalDate.of(2026, 7, 10))
                .setParameter("checkOut", LocalDate.of(2026, 7, 15))
                .getResultList();

        assertEquals(0, freeDuringBookedRange.size());
    }

    @Test
    void expiredPendingPaymentHold_doesNotBlockAvailability() {
        em.getTransaction().begin();
        Guest guest = new Guest("Hold Guest", "hold@test.com", "999");
        em.persist(guest);

        Reservation staleHold = new Reservation();
        staleHold.setConfirmationCode("HTL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        staleHold.setRoom(room);
        staleHold.setGuest(guest);
        staleHold.setCheckInDate(LocalDate.of(2026, 9, 1));
        staleHold.setCheckOutDate(LocalDate.of(2026, 9, 4));
        staleHold.setGuestsCount(1);
        staleHold.setTotalPrice(new BigDecimal("450.00"));
        staleHold.setStatus(ReservationStatus.PENDING_PAYMENT);
        staleHold.setExpiresAt(LocalDateTime.now().minusMinutes(5));
        em.persist(staleHold);
        em.getTransaction().commit();

        assertEquals(0L, countOverlaps(LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 4)));
    }

    @Test
    void concurrentDoubleBooking_withPessimisticWriteLock_allowsExactlyOneWinner() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger successes = new AtomicInteger(0);
        AtomicInteger conflicts = new AtomicInteger(0);

        Callable<Void> bookTask = () -> {
            EntityManager threadEm = emf.createEntityManager();
            ready.countDown();
            start.await(5, TimeUnit.SECONDS);
            try {
                threadEm.getTransaction().begin();
                Room lockedRoom = threadEm.find(Room.class, room.getId(), LockModeType.PESSIMISTIC_WRITE);
                Long overlaps = threadEm.createQuery(
                                "SELECT COUNT(res) FROM Reservation res " +
                                        "WHERE res.room.id = :roomId " +
                                        "AND res.status <> :cancelled " +
                                        "AND res.status <> :expired " +
                                        "AND res.checkInDate < :checkOut " +
                                        "AND res.checkOutDate > :checkIn", Long.class)
                        .setParameter("roomId", lockedRoom.getId())
                        .setParameter("cancelled", ReservationStatus.CANCELLED)
                        .setParameter("expired", ReservationStatus.EXPIRED)
                        .setParameter("checkIn", LocalDate.of(2026, 10, 1))
                        .setParameter("checkOut", LocalDate.of(2026, 10, 3))
                        .getSingleResult();
                if (overlaps == 0L) {
                    Guest g = new Guest("Concurrent Guest", "c@test.com", "111");
                    threadEm.persist(g);
                    Reservation res = new Reservation();
                    res.setConfirmationCode("HTL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
                    res.setRoom(lockedRoom);
                    res.setGuest(g);
                    res.setCheckInDate(LocalDate.of(2026, 10, 1));
                    res.setCheckOutDate(LocalDate.of(2026, 10, 3));
                    res.setGuestsCount(1);
                    res.setTotalPrice(new BigDecimal("300.00"));
                    res.setStatus(ReservationStatus.CONFIRMED);
                    threadEm.persist(res);
                    threadEm.getTransaction().commit();
                    successes.incrementAndGet();
                } else {
                    threadEm.getTransaction().rollback();
                    conflicts.incrementAndGet();
                }
            } catch (Exception e) {
                if (threadEm.getTransaction().isActive()) {
                    threadEm.getTransaction().rollback();
                }
                conflicts.incrementAndGet();
            } finally {
                threadEm.close();
            }
            return null;
        };

        List<Future<Void>> futures = List.of(pool.submit(bookTask), pool.submit(bookTask));
        ready.await(5, TimeUnit.SECONDS);
        start.countDown();
        for (Future<Void> f : futures) {
            f.get(10, TimeUnit.SECONDS);
        }
        pool.shutdown();

        assertEquals(1, successes.get());
        assertEquals(1, conflicts.get());
    }
}
