package com.hotel.reservation.web;

import com.hotel.reservation.model.*;
import com.hotel.reservation.repository.ReviewRepository;
import com.hotel.reservation.service.BookingException;
import com.hotel.reservation.service.ReclamationService;
import com.hotel.reservation.service.ReservationService;
import com.hotel.reservation.service.ReviewService;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet("/reservation")
public class ReservationLookupServlet extends HttpServlet {

    @Inject
    private ReservationService reservationService;

    @Inject
    private ReclamationService reclamationService;

    @Inject
    private ReviewService reviewService;

    @Inject
    private ReviewRepository reviewRepository;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("categories", ReclamationCategory.values());
        req.setAttribute("priorities", ReclamationPriority.values());

        String code = req.getParameter("code");
        if (code != null && !code.isBlank()) {
            try {
                Reservation res = reservationService.getByConfirmationCode(code);
                req.setAttribute("reservation", res);
                reservationService.getPaymentForReservation(res.getId())
                        .ifPresent(p -> req.setAttribute("payment", p));
                req.setAttribute("reclamations", reclamationService.listForReservationCode(res.getConfirmationCode()));
                reviewRepository.findByReservationId(res.getId())
                        .ifPresent(rv -> req.setAttribute("existingReview", rv));
            } catch (BookingException e) {
                req.setAttribute("error", e.getMessage());
            }
        }
        req.getRequestDispatcher("/WEB-INF/views/reservation.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String code = req.getParameter("code");
        String action = req.getParameter("action");
        HttpSession session = req.getSession();
        User currentUser = (User) session.getAttribute("currentUser");
        String actor = currentUser != null ? currentUser.getUsername() : null;

        try {
            if ("pay".equals(action)) {
                String method = req.getParameter("paymentMethod");
                String cardNumber = req.getParameter("cardNumber");
                Payment p = reservationService.confirmAndPay(code, method, cardNumber, actor);
                session.setAttribute("flashSuccess",
                        "Payment confirmed (" + p.getTransactionRef() + "). Your booking is now CONFIRMED!");
            } else if ("reclamation".equals(action)) {
                ReclamationCategory category = ReclamationCategory.valueOf(req.getParameter("category"));
                ReclamationPriority priority = ReclamationPriority.valueOf(req.getParameter("priority"));
                String title = req.getParameter("title");
                String description = req.getParameter("description");
                reclamationService.submitByGuest(code, category, priority, title, description, currentUser);
                session.setAttribute("flashSuccess", "Reclamation submitted. Our maintenance & front desk team has been notified.");
            } else if ("review".equals(action)) {
                int rating = Integer.parseInt(req.getParameter("rating"));
                String comment = req.getParameter("comment");
                reviewService.submitReview(code, rating, comment, currentUser);
                session.setAttribute("flashSuccess", "Thank you for reviewing your stay!");
            } else {
                reservationService.cancelByCode(code);
                session.setAttribute("flashSuccess", "Reservation " + code + " has been cancelled.");
            }
        } catch (BookingException e) {
            session.setAttribute("flashError", e.getMessage());
        } catch (Exception e) {
            session.setAttribute("flashError", "Invalid request parameters. Please check your input.");
        }

        String encodedCode = code == null ? "" : URLEncoder.encode(code.trim(), StandardCharsets.UTF_8);
        resp.sendRedirect(req.getContextPath() + "/reservation?code=" + encodedCode);
    }
}
