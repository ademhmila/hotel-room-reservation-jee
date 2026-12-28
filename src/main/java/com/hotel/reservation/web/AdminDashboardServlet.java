package com.hotel.reservation.web;

import com.hotel.reservation.model.*;
import com.hotel.reservation.service.*;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;

@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {

    @Inject
    private RoomService roomService;

    @Inject
    private AuthService authService;

    @Inject
    private ReservationService reservationService;

    @Inject
    private SettingsService settingsService;

    @Inject
    private ReclamationService reclamationService;

    @Inject
    private ReviewService reviewService;

    @Inject
    private AuditService auditService;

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
        req.setAttribute("users", authService.listAllUsers());
        req.setAttribute("reservations", reservationService.listAllReservations());
        req.setAttribute("reclamations", reclamationService.listAll());
        req.setAttribute("reviews", reviewService.listAll());
        req.setAttribute("auditLogs", auditService.listRecent(25));
        req.setAttribute("roles", Role.values());
        req.setAttribute("housekeepingStatuses", HousekeepingStatus.values());
        req.getRequestDispatcher("/WEB-INF/views/admin-dashboard.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getParameter("action");
        HttpSession session = req.getSession();
        User currentUser = (User) session.getAttribute("currentUser");
        String actor = currentUser != null ? currentUser.getUsername() : "ADMIN";

        try {
            if ("updateSettings".equals(action)) {
                settingsService.updateSettings(
                        req.getParameter("hotelName"),
                        req.getParameter("tagline"),
                        req.getParameter("aboutText"),
                        req.getParameter("phone"),
                        req.getParameter("email"),
                        req.getParameter("address"),
                        req.getParameter("checkInTime"),
                        req.getParameter("checkOutTime"),
                        req.getParameter("currency"),
                        Integer.parseInt(req.getParameter("holdMinutes")),
                        Integer.parseInt(req.getParameter("cancellationDeadlineHours")),
                        "true".equals(req.getParameter("bookingEnabled")),
                        req.getParameter("amenitiesSummary"),
                        actor);
                session.setAttribute("flashSuccess", "Site settings saved.");
            } else if ("createRoomType".equals(action)) {
                String name = req.getParameter("name");
                String description = req.getParameter("description");
                int capacity = Integer.parseInt(req.getParameter("capacity"));
                BigDecimal rate = new BigDecimal(req.getParameter("nightlyRate"));
                String imageUrl = req.getParameter("imageUrl");
                String amenities = req.getParameter("amenities");
                roomService.createRoomType(name, description, capacity, rate, imageUrl, amenities);
                session.setAttribute("flashSuccess", "Room type created.");
            } else if ("updateRoomType".equals(action)) {
                Long id = Long.parseLong(req.getParameter("roomTypeId"));
                String name = req.getParameter("name");
                String description = req.getParameter("description");
                int capacity = Integer.parseInt(req.getParameter("capacity"));
                BigDecimal rate = new BigDecimal(req.getParameter("nightlyRate"));
                String imageUrl = req.getParameter("imageUrl");
                String amenities = req.getParameter("amenities");
                roomService.updateRoomType(id, name, description, capacity, rate, imageUrl, amenities, actor);
                session.setAttribute("flashSuccess", "Room type updated.");
            } else if ("createRoom".equals(action)) {
                String roomNumber = req.getParameter("roomNumber");
                int floor = Integer.parseInt(req.getParameter("floor"));
                Long roomTypeId = Long.parseLong(req.getParameter("roomTypeId"));
                String imageUrl = req.getParameter("imageUrl");
                roomService.createRoom(roomNumber, floor, roomTypeId, imageUrl);
                session.setAttribute("flashSuccess", "Room " + roomNumber + " created.");
            } else if ("updateRoom".equals(action)) {
                Long roomId = Long.parseLong(req.getParameter("roomId"));
                String roomNumber = req.getParameter("roomNumber");
                int floor = Integer.parseInt(req.getParameter("floor"));
                Long roomTypeId = Long.parseLong(req.getParameter("roomTypeId"));
                String imageUrl = req.getParameter("imageUrl");
                roomService.updateRoom(roomId, roomNumber, floor, roomTypeId, imageUrl, actor);
                session.setAttribute("flashSuccess", "Room updated.");
            } else if ("updateRoomStatus".equals(action)) {
                Long roomId = Long.parseLong(req.getParameter("roomId"));
                HousekeepingStatus status = HousekeepingStatus.valueOf(req.getParameter("status"));
                roomService.updateRoomStatus(roomId, status, actor);
                session.setAttribute("flashSuccess", "Room status updated.");
            } else if ("createUser".equals(action)) {
                String username = req.getParameter("username");
                String password = req.getParameter("password");
                String fullName = req.getParameter("fullName");
                Role role = Role.valueOf(req.getParameter("role"));
                authService.createUser(username, password, fullName, role);
                session.setAttribute("flashSuccess", "User " + username + " created.");
            } else if ("toggleUser".equals(action)) {
                Long userId = Long.parseLong(req.getParameter("userId"));
                authService.toggleUserActive(userId, currentUser.getId(), actor);
                session.setAttribute("flashSuccess", "User status toggled.");
            } else if ("changeUserRole".equals(action)) {
                Long userId = Long.parseLong(req.getParameter("userId"));
                Role role = Role.valueOf(req.getParameter("role"));
                authService.updateUserRole(userId, role, currentUser.getId(), actor);
                session.setAttribute("flashSuccess", "User role updated.");
            } else if ("resetPassword".equals(action)) {
                Long userId = Long.parseLong(req.getParameter("userId"));
                String newPass = req.getParameter("newPassword");
                authService.resetPassword(userId, newPass, actor);
                session.setAttribute("flashSuccess", "Password reset successfully.");
            } else if ("createSeasonalRate".equals(action)) {
                Long roomTypeId = Long.parseLong(req.getParameter("roomTypeId"));
                String seasonName = req.getParameter("seasonName");
                LocalDate startDate = LocalDate.parse(req.getParameter("startDate"));
                LocalDate endDate = LocalDate.parse(req.getParameter("endDate"));
                BigDecimal rate = new BigDecimal(req.getParameter("nightlyRate"));
                roomService.createSeasonalRate(roomTypeId, seasonName, startDate, endDate, rate, actor);
                session.setAttribute("flashSuccess", "Seasonal rate created.");
            } else if ("deleteSeasonalRate".equals(action)) {
                Long rateId = Long.parseLong(req.getParameter("rateId"));
                roomService.deleteSeasonalRate(rateId, actor);
                session.setAttribute("flashSuccess", "Seasonal rate removed.");
            } else if ("toggleReview".equals(action)) {
                Long reviewId = Long.parseLong(req.getParameter("reviewId"));
                reviewService.toggleApproval(reviewId, actor);
                session.setAttribute("flashSuccess", "Review visibility updated.");
            } else if ("resolveReclamation".equals(action)) {
                Long reclamationId = Long.parseLong(req.getParameter("reclamationId"));
                String notes = req.getParameter("resolutionNotes");
                boolean restoreReady = "true".equals(req.getParameter("restoreRoomReady"));
                reclamationService.resolve(reclamationId, notes, restoreReady, currentUser);
                session.setAttribute("flashSuccess", "Reclamation resolved.");
            } else if ("purgeExpired".equals(action)) {
                int purged = reservationService.expireStalePendingReservations();
                session.setAttribute("flashSuccess", "Purged " + purged + " expired unpaid reservation hold(s).");
            } else if ("confirmBooking".equals(action)) {
                Long reservationId = Long.parseLong(req.getParameter("reservationId"));
                reservationService.confirmByStaff(reservationId, actor);
                session.setAttribute("flashSuccess", "Reservation confirmed.");
            } else if ("cancelBooking".equals(action)) {
                String code = req.getParameter("code");
                reservationService.cancelByCode(code);
                session.setAttribute("flashSuccess", "Reservation " + code + " cancelled.");
            } else {
                session.setAttribute("flashError", "Unknown admin action.");
            }
        } catch (BookingException e) {
            session.setAttribute("flashError", e.getMessage());
        } catch (Exception e) {
            session.setAttribute("flashError", "Invalid input values. Please check the form.");
        }

        resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
    }
}
