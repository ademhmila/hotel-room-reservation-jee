package com.hotel.reservation;

import com.hotel.reservation.api.AdminResource;
import com.hotel.reservation.api.HousekeepingResource;
import com.hotel.reservation.model.Role;
import com.hotel.reservation.model.User;
import com.hotel.reservation.service.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProtectedResourceAuthTest {

    @Mock private HousekeepingService housekeepingService;
    @Mock private ReservationService reservationService;
    @Mock private ReclamationService reclamationService;
    @Mock private RoomService roomService;
    @Mock private AuthService authService;
    @Mock private HttpServletRequest request;
    @Mock private HttpSession session;

    @InjectMocks private HousekeepingResource housekeepingResource;
    @InjectMocks private AdminResource adminResource;

    @Test
    void housekeepingEndpoint_withoutSession_returns401() {
        when(request.getSession(false)).thenReturn(null);
        BookingException ex = assertThrows(BookingException.class, () -> housekeepingResource.getActiveTasks());
        assertEquals(401, ex.getStatusCode());
    }

    @Test
    void housekeepingEndpoint_withGuestRole_returns403() {
        User guest = new User("guest1", "hash", "Guest", Role.GUEST);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(guest);

        BookingException ex = assertThrows(BookingException.class, () -> housekeepingResource.getActiveTasks());
        assertEquals(403, ex.getStatusCode());
    }

    @Test
    void adminStatsEndpoint_withStaffRole_returns403() {
        User staff = new User("staff", "hash", "Staff", Role.STAFF);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(staff);

        BookingException ex = assertThrows(BookingException.class, () -> adminResource.getStats());
        assertEquals(403, ex.getStatusCode());
    }
}
