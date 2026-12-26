package com.hotel.reservation.api;

import com.hotel.reservation.api.ApiDtos.*;
import com.hotel.reservation.model.Reservation;
import com.hotel.reservation.service.BookingException;
import com.hotel.reservation.service.ReservationService;
import com.hotel.reservation.service.RoomService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@Path("/")
@Produces(MediaType.APPLICATION_JSON)
public class HotelResource {

    @Inject
    private RoomService roomService;

    @Inject
    private ReservationService reservationService;

    @GET
    @Path("/room-types")
    public List<RoomTypeDto> getRoomTypes() {
        return roomService.listAllRoomTypes().stream()
                .map(rt -> new RoomTypeDto(rt.getId(), rt.getName(), rt.getDescription(), rt.getCapacity(), rt.getNightlyRate()))
                .toList();
    }

    @GET
    @Path("/availability")
    public List<RoomDto> searchAvailability(@QueryParam("from") String from,
                                            @QueryParam("to") String to,
                                            @QueryParam("guests") @DefaultValue("1") int guests) {
        if (from == null || to == null) {
            throw new BookingException("Query parameters 'from' and 'to' (YYYY-MM-DD) are required.", 400);
        }
        try {
            LocalDate checkIn = LocalDate.parse(from);
            LocalDate checkOut = LocalDate.parse(to);
            return reservationService.searchAvailableRooms(checkIn, checkOut, guests).stream()
                    .map(r -> new RoomDto(r.getId(), r.getRoomNumber(), r.getFloor(),
                            r.getRoomType().getName(), r.getRoomType().getCapacity(),
                            r.getRoomType().getNightlyRate(), r.getHousekeepingStatus().name()))
                    .toList();
        } catch (DateTimeParseException e) {
            throw new BookingException("Invalid date format. Expected YYYY-MM-DD.", 400);
        }
    }

    @POST
    @Path("/reservations")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createReservation(CreateReservationRequest req) {
        if (req == null || req.roomId() == null || req.checkIn() == null || req.checkOut() == null) {
            throw new BookingException("Missing required reservation fields.", 400);
        }
        try {
            Reservation res = reservationService.createReservation(
                    req.roomId(), LocalDate.parse(req.checkIn()), LocalDate.parse(req.checkOut()),
                    req.guestsCount(), req.guestName(), req.guestEmail(), req.guestPhone());
            return Response.status(Response.Status.CREATED).entity(toDto(res)).build();
        } catch (DateTimeParseException e) {
            throw new BookingException("Invalid date format. Expected YYYY-MM-DD.", 400);
        }
    }

    @GET
    @Path("/reservations/{code}")
    public ReservationDto getReservation(@PathParam("code") String code) {
        return toDto(reservationService.getByConfirmationCode(code));
    }

    @DELETE
    @Path("/reservations/{code}")
    public Response cancelReservation(@PathParam("code") String code) {
        reservationService.cancelByCode(code);
        return Response.noContent().build();
    }

    private ReservationDto toDto(Reservation res) {
        return new ReservationDto(
                res.getConfirmationCode(), res.getStatus().name(),
                res.getRoom().getRoomNumber(), res.getRoom().getRoomType().getName(),
                res.getCheckInDate().toString(), res.getCheckOutDate().toString(),
                res.getGuestsCount(), res.getTotalPrice(), res.getGuest().getFullName());
    }
}