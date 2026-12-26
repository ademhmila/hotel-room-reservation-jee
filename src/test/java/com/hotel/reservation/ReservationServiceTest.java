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
}