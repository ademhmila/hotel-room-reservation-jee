package com.hotel.reservation.web;

import com.hotel.reservation.model.Room;
import com.hotel.reservation.service.BookingException;
import com.hotel.reservation.service.BookingSessionBean;
import com.hotel.reservation.service.ReservationService;
import com.hotel.reservation.service.RoomService;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.List;

@WebServlet(urlPatterns = {"", "/search"})
public class SearchServlet extends HttpServlet {

    @Inject
    private RoomService roomService;

    @Inject
    private ReservationService reservationService;

    @Inject
    private BookingSessionBean bookingSession;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("roomTypes", roomService.listAllRoomTypes());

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

                req.setAttribute("availableRooms", available);
                req.setAttribute("checkIn", checkIn);
                req.setAttribute("checkOut", checkOut);
                req.setAttribute("guests", guests);
                req.setAttribute("nights", ChronoUnit.DAYS.between(checkIn, checkOut));
            } catch (DateTimeParseException | NumberFormatException e) {
                req.setAttribute("error", "Invalid date or guest count format.");
            } catch (BookingException e) {
                req.setAttribute("error", e.getMessage());
            }
        }

        req.getRequestDispatcher("/WEB-INF/views/index.jsp").forward(req, resp);
    }
}