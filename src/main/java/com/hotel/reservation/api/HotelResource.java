package com.hotel.reservation.api;

import com.hotel.reservation.api.ApiDtos.*;
import com.hotel.reservation.model.Payment;
import com.hotel.reservation.model.Reservation;
import com.hotel.reservation.model.Review;
import com.hotel.reservation.model.User;
import com.hotel.reservation.service.BookingException;
import com.hotel.reservation.service.ReservationService;
import com.hotel.reservation.service.ReviewService;
import com.hotel.reservation.service.RoomService;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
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

    @Inject
    private ReviewService reviewService;

    @Context
    private HttpServletRequest request;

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

    @POST
    @Path("/reservations/{code}/pay")
    @Consumes(MediaType.APPLICATION_JSON)
    public PaymentDto payReservation(@PathParam("code") String code, PaymentRequest req) {
        String method = req != null ? req.paymentMethod() : "CARD";
        String card = req != null ? req.cardNumber() : null;
        User currentUser = getSessionUser();
        Payment p = reservationService.confirmAndPay(
                code, method, card, currentUser != null ? currentUser.getUsername() : null);
        return new PaymentDto(p.getTransactionRef(), p.getAmount(), p.getPaymentMethod(),
                p.getCardLast4(), p.getStatus().name(), p.getPaidAt().toString());
    }

    @POST
    @Path("/reservations/{code}/review")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response reviewReservation(@PathParam("code") String code, ReviewRequest req) {
        if (req == null) {
            throw new BookingException("Review body is required.", 400);
        }
        Review rv = reviewService.submitReview(code, req.rating(), req.comment(), getSessionUser());
        ReviewDto dto = new ReviewDto(rv.getId(), rv.getReservation().getRoom().getRoomType().getName(),
                rv.getReservation().getGuest().getFullName(), rv.getRating(), rv.getComment(), rv.isApproved());
        return Response.status(Response.Status.CREATED).entity(dto).build();
    }

    @GET
    @Path("/reviews")
    public List<ReviewDto> getApprovedReviews() {
        return reviewService.listApproved().stream()
                .map(rv -> new ReviewDto(rv.getId(), rv.getReservation().getRoom().getRoomType().getName(),
                        rv.getReservation().getGuest().getFullName(), rv.getRating(), rv.getComment(), rv.isApproved()))
                .toList();
    }

    @DELETE
    @Path("/reservations/{code}")
    public Response cancelReservation(@PathParam("code") String code) {
        reservationService.cancelByCode(code);
        return Response.noContent().build();
    }

    private User getSessionUser() {
        if (request == null) {
            return null;
        }
        HttpSession session = request.getSession(false);
        return session != null ? (User) session.getAttribute("currentUser") : null;
    }

    private ReservationDto toDto(Reservation res) {
        return new ReservationDto(
                res.getConfirmationCode(), res.getStatus().name(),
                res.getRoom().getRoomNumber(), res.getRoom().getRoomType().getName(),
                res.getCheckInDate().toString(), res.getCheckOutDate().toString(),
                res.getGuestsCount(), res.getTotalPrice(), res.getGuest().getFullName());
    }
}
