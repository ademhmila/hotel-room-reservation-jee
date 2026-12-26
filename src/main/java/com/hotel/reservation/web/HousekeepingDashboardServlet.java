package com.hotel.reservation.web;

import com.hotel.reservation.model.User;
import com.hotel.reservation.service.BookingException;
import com.hotel.reservation.service.HousekeepingService;
import com.hotel.reservation.service.NotificationHubBean;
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

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("activeTasks", housekeepingService.listActiveTasks());
        req.setAttribute("completedTasks", housekeepingService.listRecentCompleted());
        req.setAttribute("notifications", notificationHub.getRecentNotifications());
        req.getRequestDispatcher("/WEB-INF/views/housekeeping-dashboard.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getParameter("action");
        String taskIdParam = req.getParameter("taskId");
        User currentUser = (User) req.getSession().getAttribute("currentUser");

        try {
            Long taskId = Long.parseLong(taskIdParam);
            if ("claim".equals(action)) {
                housekeepingService.claimTask(taskId, currentUser.getId());
                req.getSession().setAttribute("flashSuccess", "Task claimed! Room is now CLEANING.");
            } else if ("complete".equals(action)) {
                housekeepingService.completeTask(taskId, currentUser.getId());
                req.getSession().setAttribute("flashSuccess", "Cleaning completed! Room is now READY for check-in.");
            } else {
                req.getSession().setAttribute("flashError", "Unknown action.");
            }
        } catch (BookingException e) {
            req.getSession().setAttribute("flashError", e.getMessage());
        } catch (OptimisticLockException e) {
            req.getSession().setAttribute("flashError", "Conflict: another housekeeper just claimed this room.");
        } catch (NumberFormatException e) {
            req.getSession().setAttribute("flashError", "Invalid task ID.");
        }

        resp.sendRedirect(req.getContextPath() + "/housekeeping/dashboard");
    }
}