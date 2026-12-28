package com.hotel.reservation.web;

import com.hotel.reservation.model.Reservation;
import com.hotel.reservation.model.User;
import com.hotel.reservation.service.BookingException;
import com.hotel.reservation.service.ReservationService;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.time.LocalDate;

@WebServlet("/book")
public class BookingServlet extends HttpServlet {

    @Inject
    private ReservationService reservationService;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            Long roomId = Long.parseLong(req.getParameter("roomId"));
            LocalDate checkIn = LocalDate.parse(req.getParameter("checkIn"));
            LocalDate checkOut = LocalDate.parse(req.getParameter("checkOut"));
            int guests = Integer.parseInt(req.getParameter("guests"));
            String guestName = req.getParameter("guestName");
            String guestEmail = req.getParameter("guestEmail");
            String guestPhone = req.getParameter("guestPhone");
            String specialRequests = req.getParameter("specialRequests");

            HttpSession session = req.getSession(false);
            User currentUser = session != null ? (User) session.getAttribute("currentUser") : null;

            Reservation reservation = reservationService.createAdvanceReservation(
                    roomId, checkIn, checkOut, guests, guestName, guestEmail, guestPhone, specialRequests, currentUser);

            // Post/Redirect/Get (PRG) to confirmation & online payment page
            resp.sendRedirect(req.getContextPath() + "/reservation?code=" + reservation.getConfirmationCode() + "&created=true");
        } catch (BookingException e) {
            req.getSession().setAttribute("flashError", e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/search");
        } catch (Exception e) {
            req.getSession().setAttribute("flashError", "Invalid booking input. Please check your fields.");
            resp.sendRedirect(req.getContextPath() + "/search");
        }
    }
}
