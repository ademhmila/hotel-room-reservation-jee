package com.hotel.reservation.web;

import com.hotel.reservation.model.HousekeepingStatus;
import com.hotel.reservation.model.ReservationStatus;
import com.hotel.reservation.model.User;
import com.hotel.reservation.service.*;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;

@WebServlet("/manager/dashboard")
public class ManagerDashboardServlet extends HttpServlet {

    @Inject
    private ReservationService reservationService;

    @Inject
    private RoomService roomService;

    @Inject
    private ReclamationService reclamationService;

    @Inject
    private ReviewService reviewService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("paidRevenue", reservationService.sumPaidRevenue());
        req.setAttribute("confirmedCount", reservationService.countByStatus(ReservationStatus.CONFIRMED));
        req.setAttribute("checkedInCount", reservationService.countByStatus(ReservationStatus.CHECKED_IN));
        req.setAttribute("pendingPaymentCount", reservationService.countByStatus(ReservationStatus.PENDING_PAYMENT));
        req.setAttribute("openReclamationsCount", reclamationService.countOpen());

        req.setAttribute("roomTypes", roomService.listAllRoomTypes());
        req.setAttribute("rooms", roomService.listAllRooms());
        req.setAttribute("seasonalRates", roomService.listSeasonalRates());
        req.setAttribute("reviews", reviewService.listAll());
        req.setAttribute("reclamations", reclamationService.listAll());
        req.setAttribute("reservations", reservationService.listAllReservations());
        req.setAttribute("housekeepingStatuses", HousekeepingStatus.values());
        req.getRequestDispatcher("/WEB-INF/views/manager-dashboard.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getParameter("action");
        HttpSession session = req.getSession();
        User currentUser = (User) session.getAttribute("currentUser");
        String actor = currentUser != null ? currentUser.getUsername() : "MANAGER";

        try {
            if ("createSeasonalRate".equals(action)) {
                Long roomTypeId = Long.parseLong(req.getParameter("roomTypeId"));
                String seasonName = req.getParameter("seasonName");
                LocalDate startDate = LocalDate.parse(req.getParameter("startDate"));
                LocalDate endDate = LocalDate.parse(req.getParameter("endDate"));
                BigDecimal rate = new BigDecimal(req.getParameter("nightlyRate"));
                roomService.createSeasonalRate(roomTypeId, seasonName, startDate, endDate, rate, actor);
                session.setAttribute("flashSuccess", "Seasonal rate created.");
            } else if ("deleteSeasonalRate".equals(action)) {
                Long id = Long.parseLong(req.getParameter("rateId"));
                roomService.deleteSeasonalRate(id, actor);
                session.setAttribute("flashSuccess", "Seasonal rate deleted.");
            } else if ("toggleReview".equals(action)) {
                Long reviewId = Long.parseLong(req.getParameter("reviewId"));
                reviewService.toggleApproval(reviewId, actor);
                session.setAttribute("flashSuccess", "Review visibility updated.");
            } else if ("updateRoomStatus".equals(action)) {
                Long roomId = Long.parseLong(req.getParameter("roomId"));
                HousekeepingStatus status = HousekeepingStatus.valueOf(req.getParameter("status"));
                roomService.updateRoomStatus(roomId, status, actor);
                session.setAttribute("flashSuccess", "Room status updated.");
            } else {
                session.setAttribute("flashError", "Unknown manager action.");
            }
        } catch (BookingException e) {
            session.setAttribute("flashError", e.getMessage());
        } catch (Exception e) {
            session.setAttribute("flashError", "Invalid input values. Please check the form.");
        }

        resp.sendRedirect(req.getContextPath() + "/manager/dashboard");
    }
}
