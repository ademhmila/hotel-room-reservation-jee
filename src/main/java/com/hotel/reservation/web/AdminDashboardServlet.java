package com.hotel.reservation.web;

import com.hotel.reservation.model.Role;
import com.hotel.reservation.service.AuthService;
import com.hotel.reservation.service.BookingException;
import com.hotel.reservation.service.RoomService;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {

    @Inject
    private RoomService roomService;

    @Inject
    private AuthService authService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("roomTypes", roomService.listAllRoomTypes());
        req.setAttribute("rooms", roomService.listAllRooms());
        req.setAttribute("users", authService.listAllUsers());
        req.setAttribute("roles", Role.values());
        req.getRequestDispatcher("/WEB-INF/views/admin-dashboard.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getParameter("action");

        try {
            if ("createRoomType".equals(action)) {
                String name = req.getParameter("name");
                String description = req.getParameter("description");
                int capacity = Integer.parseInt(req.getParameter("capacity"));
                BigDecimal rate = new BigDecimal(req.getParameter("nightlyRate"));
                roomService.createRoomType(name, description, capacity, rate);
                req.getSession().setAttribute("flashSuccess", "Room type created.");
            } else if ("createRoom".equals(action)) {
                String roomNumber = req.getParameter("roomNumber");
                int floor = Integer.parseInt(req.getParameter("floor"));
                Long roomTypeId = Long.parseLong(req.getParameter("roomTypeId"));
                roomService.createRoom(roomNumber, floor, roomTypeId);
                req.getSession().setAttribute("flashSuccess", "Room " + roomNumber + " created.");
            } else if ("createUser".equals(action)) {
                String username = req.getParameter("username");
                String password = req.getParameter("password");
                String fullName = req.getParameter("fullName");
                Role role = Role.valueOf(req.getParameter("role"));
                authService.createUser(username, password, fullName, role);
                req.getSession().setAttribute("flashSuccess", "User " + username + " created.");
            } else {
                req.getSession().setAttribute("flashError", "Unknown admin action.");
            }
        } catch (BookingException e) {
            req.getSession().setAttribute("flashError", e.getMessage());
        } catch (Exception e) {
            req.getSession().setAttribute("flashError", "Invalid input values. Please check the form.");
        }

        resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
    }
}