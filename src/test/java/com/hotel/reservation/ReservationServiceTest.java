package com.hotel.reservation;

import com.hotel.reservation.model.*;
import com.hotel.reservation.repository.*;
import com.hotel.reservation.service.BookingException;
import com.hotel.reservation.service.NotificationHubBean;
import com.hotel.reservation.service.ReservationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock private RoomRepository roomRepository;
    @Mock private GuestRepository guestRepository;
    @Mock private ReservationRepository reservationRepository;
    @Mock private CleaningTaskRepository cleaningTaskRepository;
    @Mock private NotificationHubBean notificationHub;
    @Mock private PaymentRepository paymentRepository;

    @InjectMocks
    private ReservationService reservationService;

    @Test
    void calculateTotalPrice_oneNightStay_returnsExactRate() {
        BigDecimal total = reservationService.calculateTotalPrice(
                LocalDate.of(2026, 7, 10), LocalDate.of(2026, 7, 11), new BigDecimal("140.00"));
        assertEquals(new BigDecimal("140.00"), total);
    }

    @Test
    void calculateTotalPrice_fourNights_multipliesByNightsNotDays() {
        BigDecimal total = reservationService.calculateTotalPrice(
                LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 5), new BigDecimal("100.00"));
        assertEquals(new BigDecimal("400.00"), total);
    }

    @Test
    void validateDateRange_invertedOrSameDay_throws400() {
        BookingException sameDay = assertThrows(BookingException.class, () ->
                reservationService.validateDateRange(LocalDate.of(2026, 7, 10), LocalDate.of(2026, 7, 10)));
        assertEquals(400, sameDay.getStatusCode());

        BookingException inverted = assertThrows(BookingException.class, () ->
                reservationService.validateDateRange(LocalDate.of(2026, 7, 12), LocalDate.of(2026, 7, 10)));
        assertEquals(400, inverted.getStatusCode());
    }

    @Test
    void checkIn_whenRoomIsDirty_throws409Conflict() {
        RoomType type = new RoomType("Single", "Desc", 1, new BigDecimal("80.00"));
        Room room = new Room("101", 1, type);
        room.setHousekeepingStatus(HousekeepingStatus.DIRTY);

        Reservation res = new Reservation();
        res.setId(1L);
        res.setRoom(room);
        res.setStatus(ReservationStatus.CONFIRMED);

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(res));

        BookingException ex = assertThrows(BookingException.class, () -> reservationService.checkIn(1L));
        assertEquals(409, ex.getStatusCode());
    }

    @Test
    void checkOut_marksRoomDirtyAndCreatesCleaningTask() {
        RoomType type = new RoomType("Double", "Desc", 2, new BigDecimal("140.00"));
        Room room = new Room("201", 2, type);
        room.setHousekeepingStatus(HousekeepingStatus.READY);

        Reservation res = new Reservation();
        res.setId(2L);
        res.setConfirmationCode("HTL-TEST1234");
        res.setRoom(room);
        res.setStatus(ReservationStatus.CHECKED_IN);

        when(reservationRepository.findById(2L)).thenReturn(Optional.of(res));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(i -> i.getArgument(0));

        Reservation result = reservationService.checkOut(2L);

        assertEquals(ReservationStatus.CHECKED_OUT, result.getStatus());
        assertEquals(HousekeepingStatus.DIRTY, room.getHousekeepingStatus());
        verify(cleaningTaskRepository, times(1)).save(any(CleaningTask.class));
        verify(notificationHub, times(1)).notifyHousekeeping(eq("201"), anyString());
    }

    @Test
    void confirmAndPay_whenHoldExpired_marksExpiredAndThrows409() {
        Reservation res = new Reservation();
        res.setConfirmationCode("HTL-EXP1234");
        res.setStatus(ReservationStatus.PENDING_PAYMENT);
        res.setPaymentStatus(PaymentStatus.UNPAID);
        res.setExpiresAt(LocalDateTime.now().minusMinutes(2));

        when(reservationRepository.findByConfirmationCode("HTL-EXP1234")).thenReturn(Optional.of(res));

        BookingException ex = assertThrows(BookingException.class, () ->
                reservationService.confirmAndPay("HTL-EXP1234", "CARD", "4242424242424242", "guest"));
        assertEquals(409, ex.getStatusCode());
        assertEquals(ReservationStatus.EXPIRED, res.getStatus());
    }

    @Test
    void confirmAndPay_validCard_masksLast4AndConfirmsBooking() {
        RoomType type = new RoomType("Suite", "Desc", 4, new BigDecimal("250.00"));
        Room room = new Room("301", 3, type);
        Guest guest = new Guest("Adem", "adem@test.com", "123");

        Reservation res = new Reservation();
        res.setConfirmationCode("HTL-PAY1234");
        res.setRoom(room);
        res.setGuest(guest);
        res.setTotalPrice(new BigDecimal("500.00"));
        res.setStatus(ReservationStatus.PENDING_PAYMENT);
        res.setPaymentStatus(PaymentStatus.UNPAID);
        res.setExpiresAt(LocalDateTime.now().plusMinutes(10));

        when(reservationRepository.findByConfirmationCode("HTL-PAY1234")).thenReturn(Optional.of(res));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(i -> i.getArgument(0));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(i -> i.getArgument(0));

        Payment payment = reservationService.confirmAndPay("HTL-PAY1234", "CARD", "4242424242425678", "guest");

        assertEquals("5678", payment.getCardLast4());
        assertEquals(PaymentStatus.PAID, payment.getStatus());
        assertEquals(ReservationStatus.CONFIRMED, res.getStatus());
        assertEquals(PaymentStatus.PAID, res.getPaymentStatus());
        assertNull(res.getExpiresAt());
    }
}
