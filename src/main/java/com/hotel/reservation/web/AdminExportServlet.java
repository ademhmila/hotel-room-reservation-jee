package com.hotel.reservation.web;

import com.hotel.reservation.model.Reservation;
import com.hotel.reservation.service.ReservationService;
import jakarta.inject.Inject;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet("/admin/export")
public class AdminExportServlet extends HttpServlet {

    @Inject
    private ReservationService reservationService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/csv;charset=UTF-8");
        resp.setHeader("Content-Disposition", "attachment; filename=\"reservations-export.csv\"");

        List<Reservation> all = reservationService.listAllReservations();
        PrintWriter out = resp.getWriter();
        out.println("Code,Status,PaymentStatus,GuestName,GuestEmail,RoomNumber,RoomType,CheckIn,CheckOut,Guests,TotalPrice");
        for (Reservation r : all) {
            out.printf("%s,%s,%s,%s,%s,%s,%s,%s,%s,%d,%s%n",
                    csv(r.getConfirmationCode()),
                    csv(r.getStatus().name()),
                    csv(r.getPaymentStatus().name()),
                    csv(r.getGuest().getFullName()),
                    csv(r.getGuest().getEmail()),
                    csv(r.getRoom().getRoomNumber()),
                    csv(r.getRoom().getRoomType().getName()),
                    csv(String.valueOf(r.getCheckInDate())),
                    csv(String.valueOf(r.getCheckOutDate())),
                    r.getGuestsCount(),
                    r.getTotalPrice());
        }
    }

    private String csv(String value) {
        if (value == null) {
            return "\"\"";
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
