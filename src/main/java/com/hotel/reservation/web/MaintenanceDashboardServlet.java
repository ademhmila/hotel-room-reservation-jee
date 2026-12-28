package com.hotel.reservation.web;

import com.hotel.reservation.model.ReclamationCategory;
import com.hotel.reservation.model.ReclamationPriority;
import com.hotel.reservation.model.User;
import com.hotel.reservation.service.BookingException;
import com.hotel.reservation.service.ReclamationService;
import com.hotel.reservation.service.RoomService;
import jakarta.inject.Inject;
import jakarta.persistence.OptimisticLockException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/maintenance/dashboard")
public class MaintenanceDashboardServlet extends HttpServlet {

    @Inject
    private ReclamationService reclamationService;

    @Inject
    private RoomService roomService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("reclamations", reclamationService.listAll());
        req.setAttribute("rooms", roomService.listAllRooms());
        req.setAttribute("categories", ReclamationCategory.values());
        req.setAttribute("priorities", ReclamationPriority.values());
        req.getRequestDispatcher("/WEB-INF/views/maintenance-dashboard.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getParameter("action");
        HttpSession session = req.getSession();
        User currentUser = (User) session.getAttribute("currentUser");

        try {
            if ("claim".equals(action)) {
                Long id = Long.parseLong(req.getParameter("reclamationId"));
                reclamationService.claim(id, currentUser.getId());
                session.setAttribute("flashSuccess", "Reclamation ticket claimed.");
            } else if ("resolve".equals(action)) {
                Long id = Long.parseLong(req.getParameter("reclamationId"));
                String notes = req.getParameter("resolutionNotes");
                boolean restoreReady = "true".equals(req.getParameter("restoreRoomReady"));
                reclamationService.resolve(id, notes, restoreReady, currentUser);
                session.setAttribute("flashSuccess", "Reclamation resolved.");
            } else if ("reportIssue".equals(action)) {
                Long roomId = Long.parseLong(req.getParameter("roomId"));
                ReclamationCategory category = ReclamationCategory.valueOf(req.getParameter("category"));
                ReclamationPriority priority = ReclamationPriority.valueOf(req.getParameter("priority"));
                String title = req.getParameter("title");
                String description = req.getParameter("description");
                boolean markOos = "true".equals(req.getParameter("markOutOfService"));
                reclamationService.submitInternal(roomId, category, priority, title, description, markOos, currentUser);
                session.setAttribute("flashSuccess", "Maintenance ticket logged.");
            } else {
                session.setAttribute("flashError", "Unknown action.");
            }
        } catch (BookingException e) {
            session.setAttribute("flashError", e.getMessage());
        } catch (OptimisticLockException e) {
            session.setAttribute("flashError", "Conflict: ticket was updated by another user.");
        } catch (Exception e) {
            session.setAttribute("flashError", "Invalid input values.");
        }

        resp.sendRedirect(req.getContextPath() + "/maintenance/dashboard");
    }
}
