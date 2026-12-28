package com.hotel.reservation.security;

import com.hotel.reservation.model.Role;
import com.hotel.reservation.model.User;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebFilter(urlPatterns = {"/staff/*", "/housekeeping/*", "/admin/*", "/manager/*", "/maintenance/*", "/guest/*"})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("currentUser") : null;

        if (currentUser == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String path = req.getServletPath();
        Role role = currentUser.getRole();

        if (path.startsWith("/admin") && role != Role.ADMIN) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Admin role required.");
            return;
        }
        if (path.startsWith("/manager") && role != Role.MANAGER && role != Role.ADMIN) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Manager or Admin role required.");
            return;
        }
        if (path.startsWith("/staff") && role != Role.STAFF && role != Role.MANAGER && role != Role.ADMIN) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Staff, Manager, or Admin role required.");
            return;
        }
        if (path.startsWith("/housekeeping") && role != Role.HOUSEKEEPING && role != Role.MANAGER && role != Role.ADMIN) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Housekeeping, Manager, or Admin role required.");
            return;
        }
        if (path.startsWith("/maintenance") && role != Role.MAINTENANCE && role != Role.MANAGER && role != Role.ADMIN) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Maintenance, Manager, or Admin role required.");
            return;
        }
        if (path.startsWith("/guest") && role != Role.GUEST && role != Role.ADMIN) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Guest account required.");
            return;
        }

        chain.doFilter(request, response);
    }
}
