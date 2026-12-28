package com.hotel.reservation.api;

import com.hotel.reservation.api.ApiDtos.ReclamationDto;
import com.hotel.reservation.api.ApiDtos.ReclamationRequest;
import com.hotel.reservation.model.*;
import com.hotel.reservation.service.BookingException;
import com.hotel.reservation.service.ReclamationService;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/reclamations")
@Produces(MediaType.APPLICATION_JSON)
public class ReclamationResource {

    @Inject
    private ReclamationService reclamationService;

    @Context
    private HttpServletRequest request;

    private User getSessionUser() {
        HttpSession session = request.getSession(false);
        return session != null ? (User) session.getAttribute("currentUser") : null;
    }

    private User requireStaffOrMaintenance() {
        User user = getSessionUser();
        if (user == null) {
            throw new BookingException("Authentication required.", 401);
        }
        if (user.getRole() != Role.MAINTENANCE && user.getRole() != Role.STAFF
                && user.getRole() != Role.MANAGER && user.getRole() != Role.ADMIN) {
            throw new BookingException("Maintenance, Staff, Manager, or Admin role required.", 403);
        }
        return user;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createReclamation(ReclamationRequest req) {
        if (req == null) {
            throw new BookingException("Reclamation payload is required.", 400);
        }
        try {
            ReclamationCategory category = ReclamationCategory.valueOf(req.category().toUpperCase());
            ReclamationPriority priority = (req.priority() == null || req.priority().isBlank())
                    ? ReclamationPriority.MEDIUM
                    : ReclamationPriority.valueOf(req.priority().toUpperCase());
            Reclamation saved = reclamationService.submitByGuest(
                    req.confirmationCode(), category, priority, req.title(), req.description(), getSessionUser());
            return Response.status(Response.Status.CREATED).entity(toDto(saved)).build();
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new BookingException("Invalid reclamation category or priority.", 400);
        }
    }

    @GET
    public List<ReclamationDto> listAll() {
        requireStaffOrMaintenance();
        return reclamationService.listAll().stream().map(this::toDto).toList();
    }

    @POST
    @Path("/{id}/claim")
    public ReclamationDto claim(@PathParam("id") Long id) {
        User user = requireStaffOrMaintenance();
        return toDto(reclamationService.claim(id, user.getId()));
    }

    @POST
    @Path("/{id}/resolve")
    public ReclamationDto resolve(@PathParam("id") Long id, @QueryParam("notes") String notes,
                                  @QueryParam("restoreReady") @DefaultValue("true") boolean restoreReady) {
        User user = requireStaffOrMaintenance();
        return toDto(reclamationService.resolve(id, notes, restoreReady, user));
    }

    private ReclamationDto toDto(Reclamation rec) {
        return new ReclamationDto(
                rec.getId(),
                rec.getRoom().getRoomNumber(),
                rec.getReservation() == null ? null : rec.getReservation().getConfirmationCode(),
                rec.getCategory().name(),
                rec.getPriority().name(),
                rec.getStatus().name(),
                rec.getTitle(),
                rec.getDescription(),
                rec.getReporterName(),
                rec.getAssignedTo() == null ? null : rec.getAssignedTo().getFullName(),
                rec.getResolutionNotes()
        );
    }
}
