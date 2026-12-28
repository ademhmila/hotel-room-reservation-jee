package com.hotel.reservation.api;

import com.hotel.reservation.api.ApiDtos.CleaningTaskDto;
import com.hotel.reservation.model.CleaningTask;
import com.hotel.reservation.model.Role;
import com.hotel.reservation.model.User;
import com.hotel.reservation.service.BookingException;
import com.hotel.reservation.service.HousekeepingService;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import java.util.List;

@Path("/housekeeping")
@Produces(MediaType.APPLICATION_JSON)
public class HousekeepingResource {

    @Inject
    private HousekeepingService housekeepingService;

    @Context
    private HttpServletRequest request;

    private User requireHousekeepingOrAdmin() {
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("currentUser") : null;
        if (user == null) {
            throw new BookingException("Authentication required.", 401);
        }
        if (user.getRole() != Role.HOUSEKEEPING && user.getRole() != Role.MANAGER && user.getRole() != Role.ADMIN) {
            throw new BookingException("Housekeeping, Manager, or Admin role required.", 403);
        }
        return user;
    }

    @GET
    @Path("/tasks")
    public List<CleaningTaskDto> getActiveTasks() {
        requireHousekeepingOrAdmin();
        return housekeepingService.listActiveTasks().stream().map(this::toDto).toList();
    }

    @POST
    @Path("/tasks/{id}/claim")
    public CleaningTaskDto claimTask(@PathParam("id") Long id) {
        User user = requireHousekeepingOrAdmin();
        return toDto(housekeepingService.claimTask(id, user.getId()));
    }

    @POST
    @Path("/tasks/{id}/complete")
    public CleaningTaskDto completeTask(@PathParam("id") Long id) {
        User user = requireHousekeepingOrAdmin();
        return toDto(housekeepingService.completeTask(id, user.getId()));
    }

    private CleaningTaskDto toDto(CleaningTask t) {
        return new CleaningTaskDto(
                t.getId(), t.getRoom().getRoomNumber(), t.getStatus().name(),
                t.getAssignedTo() == null ? null : t.getAssignedTo().getFullName(), t.getNotes());
    }
}