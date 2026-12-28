package com.hotel.reservation.web;

import com.hotel.reservation.model.Role;
import com.hotel.reservation.model.User;
import com.hotel.reservation.service.AuthService;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Inject
    private AuthService authService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");

        Optional<User> userOpt = authService.authenticate(username, password);
        if (userOpt.isEmpty()) {
            req.setAttribute("error", "Invalid username, password, or inactive account.");
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
            return;
        }

        // Prevent Session Fixation: invalidate old session and create a fresh one
        HttpSession oldSession = req.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        HttpSession newSession = req.getSession(true);
        User user = userOpt.get();
        newSession.setAttribute("currentUser", user);
        newSession.setAttribute("csrfToken", UUID.randomUUID().toString());

        Role role = user.getRole();
        if (role == Role.ADMIN) {
            resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
        } else if (role == Role.MANAGER) {
            resp.sendRedirect(req.getContextPath() + "/manager/dashboard");
        } else if (role == Role.HOUSEKEEPING) {
            resp.sendRedirect(req.getContextPath() + "/housekeeping/dashboard");
        } else if (role == Role.MAINTENANCE) {
            resp.sendRedirect(req.getContextPath() + "/maintenance/dashboard");
        } else if (role == Role.GUEST) {
            resp.sendRedirect(req.getContextPath() + "/guest/portal");
        } else {
            resp.sendRedirect(req.getContextPath() + "/staff/dashboard");
        }
    }
}
