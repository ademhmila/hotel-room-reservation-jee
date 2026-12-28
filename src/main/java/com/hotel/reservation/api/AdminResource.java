package com.hotel.reservation.api;

import com.hotel.reservation.api.ApiDtos.AdminStatsDto;
import com.hotel.reservation.api.ApiDtos.RoomDto;
import com.hotel.reservation.model.*;
import com.hotel.reservation.service.*;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;

@Path("/admin")
@Produces(MediaType.APPLICATION_JSON)
public class AdminResource {

    @Inject
    private ReservationService reservationService;

    @Inject
    private ReclamationService reclamationService;

    @Inject
    private RoomService roomService;

    @Inject
    private AuthService authService;

    @Context
    private HttpServletRequest request;

    private User requireAdmin() {
        HttpSession session = request.getSession(false);
        User user = session != null ? (User) session.getAttribute("currentUser") : null;
        if (user == null) {
            throw new BookingException("Authentication required.", 401);
        }
        if (user.getRole() != Role.ADMIN && user.getRole() != Role.MANAGER) {
            throw new BookingException("Admin or Manager role required.", 403);
        }
        return user;
    }

    @GET
    @Path("/stats")
    public AdminStatsDto getStats() {
        requireAdmin();
        return new AdminStatsDto(
                reservationService.sumPaidRevenue(),
                reservationService.countByStatus(ReservationStatus.CONFIRMED),
                reservationService.countByStatus(ReservationStatus.CHECKED_IN),
                reservationService.countByStatus(ReservationStatus.PENDING_PAYMENT),
                reclamationService.countOpen()
        );
    }

    @PATCH
    @Path("/rooms/{id}/status")
    public RoomDto updateRoomStatus(@PathParam("id") Long id, @QueryParam("status") String status) {
        User admin = requireAdmin();
        if (status == null || status.isBlank()) {
            throw new BookingException("Query parameter 'status' is required.", 400);
        }
        try {
            Room updated = roomService.updateRoomStatus(id, HousekeepingStatus.valueOf(status.toUpperCase()), admin.getUsername());
            return new RoomDto(updated.getId(), updated.getRoomNumber(), updated.getFloor(),
                    updated.getRoomType().getName(), updated.getRoomType().getCapacity(),
                    updated.getRoomType().getNightlyRate(), updated.getHousekeepingStatus().name());
        } catch (IllegalArgumentException e) {
            throw new BookingException("Invalid housekeeping status: " + status, 400);
        }
    }

    @PATCH
    @Path("/users/{id}/toggle-active")
    public String toggleUserActive(@PathParam("id") Long id) {
        User admin = requireAdmin();
        if (admin.getRole() != Role.ADMIN) {
            throw new BookingException("Admin role required to modify accounts.", 403);
        }
        User updated = authService.toggleUserActive(id, admin.getId(), admin.getUsername());
        return "{\"username\":\"" + updated.getUsername() + "\",\"active\":" + updated.isActive() + "}";
    }
}
