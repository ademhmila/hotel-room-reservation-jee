package com.hotel.reservation.web;

import com.hotel.reservation.model.User;
import com.hotel.reservation.service.ReclamationService;
import com.hotel.reservation.service.ReservationService;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/guest/portal")
public class GuestPortalServlet extends HttpServlet {

    @Inject
    private ReservationService reservationService;

    @Inject
    private ReclamationService reclamationService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User currentUser = (User) req.getSession().getAttribute("currentUser");
        req.setAttribute("reservations", reservationService.listForGuestUser(currentUser.getId()));
        req.setAttribute("reclamations", reclamationService.listForGuestUser(currentUser.getId()));
        req.getRequestDispatcher("/WEB-INF/views/guest-portal.jsp").forward(req, resp);
    }
}
