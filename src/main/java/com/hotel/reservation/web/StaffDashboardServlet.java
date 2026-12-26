package com.hotel.reservation.web;

import com.hotel.reservation.service.BookingException;
import com.hotel.reservation.service.NotificationHubBean;
import com.hotel.reservation.service.ReservationService;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/staff/dashboard")
public class StaffDashboardServlet extends HttpServlet {

    @Inject
    private ReservationService reservationService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("reservations", reservationService.listAllReservations());
        req.setAttribute("checkInTime", NotificationHubBean.STANDARD_CHECKIN_TIME);
        req.setAttribute("checkOutTime", NotificationHubBean.STANDARD_CHECKOUT_TIME);
        req.getRequestDispatcher("/WEB-INF/views/staff-dashboard.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getParameter("action");
        String idParam = req.getParameter("reservationId");

        try {
            Long reservationId = Long.parseLong(idParam);
            if ("checkin".equals(action)) {
                reservationService.checkIn(reservationId);
                req.getSession().setAttribute("flashSuccess", "Guest checked in successfully.");
            } else if ("checkout".equals(action)) {
                reservationService.checkOut(reservationId);
                req.getSession().setAttribute("flashSuccess", "Guest checked out. Room marked DIRTY and housekeeping notified.");
            } else {
                req.getSession().setAttribute("flashError", "Unknown action.");
            }
        } catch (BookingException e) {
            req.getSession().setAttribute("flashError", e.getMessage());
        } catch (NumberFormatException e) {
            req.getSession().setAttribute("flashError", "Invalid reservation ID.");
        }

        resp.sendRedirect(req.getContextPath() + "/staff/dashboard");
    }
}