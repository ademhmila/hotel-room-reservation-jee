package com.hotel.reservation;

import com.hotel.reservation.api.ApiDtos.CreateReservationRequest;
import com.hotel.reservation.api.HotelResource;
import com.hotel.reservation.model.*;
import com.hotel.reservation.service.BookingException;
import com.hotel.reservation.service.ReservationService;
import com.hotel.reservation.service.RoomService;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HotelResourceTest {

    @Mock private RoomService roomService;
    @Mock private ReservationService reservationService;

    @InjectMocks
    private HotelResource hotelResource;

    @Test
    void createReservation_validRequest_returns201Created() {
        RoomType type = new RoomType("Suite", "Desc", 4, new BigDecimal("250.00"));
        Room room = new Room("301", 3, type);
        Guest guest = new Guest("Adem", "adem@test.com", "123");

        Reservation res = new Reservation();
        res.setConfirmationCode("HTL-9999AAAA");
        res.setStatus(ReservationStatus.CONFIRMED);
        res.setRoom(room);
        res.setGuest(guest);
        res.setCheckInDate(LocalDate.of(2026, 8, 1));
        res.setCheckOutDate(LocalDate.of(2026, 8, 3));
        res.setGuestsCount(2);
        res.setTotalPrice(new BigDecimal("500.00"));

        when(reservationService.createReservation(anyLong(), any(), any(), anyInt(), anyString(), anyString(), anyString()))
                .thenReturn(res);

        CreateReservationRequest req = new CreateReservationRequest(
                1L, "2026-08-01", "2026-08-03", 2, "Adem", "adem@test.com", "123");

        Response response = hotelResource.createReservation(req);
        assertEquals(201, response.getStatus());
    }

    @Test
    void searchAvailability_missingDates_throws400() {
        BookingException ex = assertThrows(BookingException.class, () ->
                hotelResource.searchAvailability(null, "2026-08-05", 2));
        assertEquals(400, ex.getStatusCode());
    }

    @Test
    void cancelReservation_returns204NoContent() {
        Response response = hotelResource.cancelReservation("HTL-9999AAAA");
        assertEquals(204, response.getStatus());
    }
}
