package com.hotel.reservation.web;

import com.hotel.reservation.model.ReclamationCategory;
import com.hotel.reservation.model.ReclamationPriority;
import com.hotel.reservation.model.User;
import com.hotel.reservation.service.*;
import jakarta.inject.Inject;
import jakarta.persistence.OptimisticLockException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/housekeeping/dashboard")
public class HousekeepingDashboardServlet extends HttpServlet {

    @Inject
    private HousekeepingService housekeepingService;

    @Inject
    private NotificationHubBean notificationHub;

    @Inject
    private RoomService roomService;

    @Inject
    private ReclamationService reclamationService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("activeTasks", housekeepingService.listActiveTasks());
        req.setAttribute("completedTasks", housekeepingService.listRecentCompleted());
        req.setAttribute("notifications", notificationHub.getRecentNotifications());
        req.setAttribute("rooms", roomService.listAllRooms());
        req.setAttribute("categories", ReclamationCategory.values());
        req.setAttribute("priorities", ReclamationPriority.values());
        req.getRequestDispatcher("/WEB-INF/views/housekeeping-dashboard.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getParameter("action");
        HttpSession session = req.getSession();
        User currentUser = (User) session.getAttribute("currentUser");

        try {
            if ("claim".equals(action)) {
                Long taskId = Long.parseLong(req.getParameter("taskId"));
                housekeepingService.claimTask(taskId, currentUser.getId());
                session.setAttribute("flashSuccess", "Task claimed! Room is now CLEANING.");
            } else if ("complete".equals(action)) {
                Long taskId = Long.parseLong(req.getParameter("taskId"));
                housekeepingService.completeTask(taskId, currentUser.getId());
                session.setAttribute("flashSuccess", "Cleaning completed! Room is now READY for check-in.");
            } else if ("reportIssue".equals(action)) {
                Long roomId = Long.parseLong(req.getParameter("roomId"));
                ReclamationCategory category = ReclamationCategory.valueOf(req.getParameter("category"));
                ReclamationPriority priority = ReclamationPriority.valueOf(req.getParameter("priority"));
                String title = req.getParameter("title");
                String description = req.getParameter("description");
                boolean markOos = "true".equals(req.getParameter("markOutOfService"));
                reclamationService.submitInternal(roomId, category, priority, title, description, markOos, currentUser);
                session.setAttribute("flashSuccess", "Maintenance reclamation reported.");
            } else {
                session.setAttribute("flashError", "Unknown action.");
            }
        } catch (BookingException e) {
            session.setAttribute("flashError", e.getMessage());
        } catch (OptimisticLockException e) {
            session.setAttribute("flashError", "Conflict: another housekeeper just claimed this room.");
        } catch (Exception e) {
            session.setAttribute("flashError", "Invalid request parameters.");
        }

        resp.sendRedirect(req.getContextPath() + "/housekeeping/dashboard");
    }
}
