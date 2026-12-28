package com.hotel.reservation.web;

import com.hotel.reservation.model.*;
import com.hotel.reservation.service.*;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.time.LocalDate;

@WebServlet("/staff/dashboard")
public class StaffDashboardServlet extends HttpServlet {

    @Inject
    private ReservationService reservationService;

    @Inject
    private RoomService roomService;

    @Inject
    private ReclamationService reclamationService;

    @Inject
    private SettingsService settingsService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String statusParam = req.getParameter("status");
        String queryParam = req.getParameter("q");

        ReservationStatus filterStatus = null;
        if (statusParam != null && !statusParam.isBlank()) {
            try {
                filterStatus = ReservationStatus.valueOf(statusParam);
            } catch (IllegalArgumentException ignored) {
                filterStatus = null;
            }
        }

        HotelSettings settings = settingsService.getSettings();
        req.setAttribute("reservations", reservationService.listFiltered(filterStatus, queryParam));
        req.setAttribute("rooms", roomService.listAllRooms());
        req.setAttribute("reclamations", reclamationService.listAll());
        req.setAttribute("statuses", ReservationStatus.values());
        req.setAttribute("categories", ReclamationCategory.values());
        req.setAttribute("priorities", ReclamationPriority.values());
        req.setAttribute("selectedStatus", statusParam);
        req.setAttribute("searchQuery", queryParam);
        req.setAttribute("checkInTime", settings.getCheckInTime());
        req.setAttribute("checkOutTime", settings.getCheckOutTime());
        req.getRequestDispatcher("/WEB-INF/views/staff-dashboard.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getParameter("action");
        HttpSession session = req.getSession();
        User currentUser = (User) session.getAttribute("currentUser");
        String actor = currentUser != null ? currentUser.getUsername() : "STAFF";

        try {
            if ("checkin".equals(action)) {
                Long reservationId = Long.parseLong(req.getParameter("reservationId"));
                reservationService.checkIn(reservationId);
                session.setAttribute("flashSuccess", "Guest checked in successfully.");
            } else if ("checkout".equals(action)) {
                Long reservationId = Long.parseLong(req.getParameter("reservationId"));
                reservationService.checkOut(reservationId);
                session.setAttribute("flashSuccess", "Guest checked out. Room marked DIRTY and housekeeping notified.");
            } else if ("confirmBooking".equals(action)) {
                Long reservationId = Long.parseLong(req.getParameter("reservationId"));
                reservationService.confirmByStaff(reservationId, actor);
                session.setAttribute("flashSuccess", "Reservation confirmed by front desk.");
            } else if ("cancelBooking".equals(action)) {
                String code = req.getParameter("code");
                reservationService.cancelByCode(code);
                session.setAttribute("flashSuccess", "Reservation " + code + " cancelled.");
            } else if ("modifyDates".equals(action)) {
                Long reservationId = Long.parseLong(req.getParameter("reservationId"));
                LocalDate newCheckIn = LocalDate.parse(req.getParameter("checkIn"));
                LocalDate newCheckOut = LocalDate.parse(req.getParameter("checkOut"));
                reservationService.modifyDates(reservationId, newCheckIn, newCheckOut, actor);
                session.setAttribute("flashSuccess", "Reservation dates updated and price recalculated.");
            } else if ("walkinBook".equals(action)) {
                Long roomId = Long.parseLong(req.getParameter("roomId"));
                LocalDate checkIn = LocalDate.parse(req.getParameter("checkIn"));
                LocalDate checkOut = LocalDate.parse(req.getParameter("checkOut"));
                int guests = Integer.parseInt(req.getParameter("guests"));
                String guestName = req.getParameter("guestName");
                String guestEmail = req.getParameter("guestEmail");
                String guestPhone = req.getParameter("guestPhone");
                Reservation created = reservationService.createReservation(
                        roomId, checkIn, checkOut, guests, guestName, guestEmail, guestPhone);
                session.setAttribute("flashSuccess", "Walk-in booking created: " + created.getConfirmationCode());
            } else if ("reportIssue".equals(action)) {
                Long roomId = Long.parseLong(req.getParameter("roomId"));
                ReclamationCategory category = ReclamationCategory.valueOf(req.getParameter("category"));
                ReclamationPriority priority = ReclamationPriority.valueOf(req.getParameter("priority"));
                String title = req.getParameter("title");
                String description = req.getParameter("description");
                boolean markOos = "true".equals(req.getParameter("markOutOfService"));
                reclamationService.submitInternal(roomId, category, priority, title, description, markOos, currentUser);
                session.setAttribute("flashSuccess", "Room issue reported to maintenance.");
            } else {
                session.setAttribute("flashError", "Unknown action.");
            }
        } catch (BookingException e) {
            session.setAttribute("flashError", e.getMessage());
        } catch (Exception e) {
            session.setAttribute("flashError", "Invalid input values. Please check the form.");
        }

        resp.sendRedirect(req.getContextPath() + "/staff/dashboard");
    }
}
