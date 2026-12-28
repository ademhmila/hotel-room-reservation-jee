package com.hotel.reservation.web;

import com.hotel.reservation.model.Room;
import com.hotel.reservation.service.*;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet(urlPatterns = {"", "/search"})
public class SearchServlet extends HttpServlet {

    @Inject
    private RoomService roomService;

    @Inject
    private ReservationService reservationService;

    @Inject
    private ReviewService reviewService;

    @Inject
    private BookingSessionBean bookingSession;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("roomTypes", roomService.listAllRoomTypes());
        req.setAttribute("rooms", roomService.listAllRooms());
        req.setAttribute("reviews", reviewService.listApproved());
        req.setAttribute("avgRating", String.format("%.1f", reviewService.getAverageRating()));

        String fromParam = req.getParameter("from");
        String toParam = req.getParameter("to");
        String guestsParam = req.getParameter("guests");

        if (fromParam != null && toParam != null && !fromParam.isBlank() && !toParam.isBlank()) {
            try {
                LocalDate checkIn = LocalDate.parse(fromParam);
                LocalDate checkOut = LocalDate.parse(toParam);
                int guests = (guestsParam == null || guestsParam.isBlank()) ? 1 : Integer.parseInt(guestsParam);

                List<Room> available = reservationService.searchAvailableRooms(checkIn, checkOut, guests);
                bookingSession.rememberSearch(checkIn, checkOut, guests);

                Map<Long, BigDecimal> roomPrices = new HashMap<>();
                for (Room room : available) {
                    roomPrices.put(room.getId(), reservationService.calculateTotalPrice(checkIn, checkOut, room.getRoomType()));
                }

                req.setAttribute("availableRooms", available);
                req.setAttribute("roomPrices", roomPrices);
                req.setAttribute("checkIn", checkIn);
                req.setAttribute("checkOut", checkOut);
                req.setAttribute("guests", guests);
                req.setAttribute("nights", ChronoUnit.DAYS.between(checkIn, checkOut));
            } catch (DateTimeParseException | NumberFormatException e) {
                req.setAttribute("error", "Invalid date or guest count format.");
            } catch (BookingException e) {
                req.setAttribute("error", e.getMessage());
            }
        } else if (bookingSession.getLastCheckIn() != null && bookingSession.getLastCheckOut() != null) {
            req.setAttribute("checkIn", bookingSession.getLastCheckIn());
            req.setAttribute("checkOut", bookingSession.getLastCheckOut());
            req.setAttribute("guests", bookingSession.getLastGuestsCount());
        }

        req.getRequestDispatcher("/WEB-INF/views/index.jsp").forward(req, resp);
    }
}
