package com.hotel.reservation.web;

import com.hotel.reservation.model.Reservation;
import com.hotel.reservation.service.BookingException;
import com.hotel.reservation.service.ReservationService;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/reservation")
public class ReservationLookupServlet extends HttpServlet {

    @Inject
    private ReservationService reservationService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String code = req.getParameter("code");
        if (code != null && !code.isBlank()) {
            try {
                Reservation res = reservationService.getByConfirmationCode(code);
                req.setAttribute("reservation", res);
            } catch (BookingException e) {
                req.setAttribute("error", e.getMessage());
            }
        }
        req.getRequestDispatcher("/WEB-INF/views/reservation.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String code = req.getParameter("code");
        try {
            reservationService.cancelByCode(code);
            req.getSession().setAttribute("flashSuccess", "Reservation " + code + " has been cancelled.");
        } catch (BookingException e) {
            req.getSession().setAttribute("flashError", e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/reservation?code=" + code);
    }
}