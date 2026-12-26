package com.alangmanja.controller;

import com.alangmanja.dao.*;
import com.alangmanja.model.*;
import com.alangmanja.util.Auth;
import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/** BBQ booking. */
@WebServlet(urlPatterns = {"/bbq"})
public class BBQBookingHandler extends HttpServlet {
    private final ReservationDA reservations = new ReservationDA();
    private final BBQBookingDA bbqs = new BBQBookingDA();

    private void show(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            req.setAttribute("takenBbqDates", bbqs.takenDatesJson());
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        req.getRequestDispatcher("/BBQBookingForm.jsp").forward(req, res);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (Auth.customer(req, res) != null) show(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Customer u = Auth.customer(req, res);
        if (u == null) return;
        req.setCharacterEncoding("UTF-8");
        try {
            String error = bbq(req, u);
            if (error == null) { res.sendRedirect(req.getContextPath() + req.getAttribute("redirect")); return; }
            req.setAttribute("error", error);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        show(req, res);
    }

    private String bbq(HttpServletRequest req, Customer u) throws SQLException {
        String pkg = Auth.str(req, "pkg");
        double price = "Standard".equals(pkg) ? 30 : "Premium".equals(pkg) ? 50 : "Deluxe".equals(pkg) ? 80 : 0;
        int pax = Auth.intParam(req, "pax");
        Reservation stay = null;
        if (price == 0) return "Choose a BBQ package.";
        if (pax < 1 || pax > 12) return "Number of people must be between 1 and 12.";
        int maxPax = "Standard".equals(pkg) ? 4 : "Premium".equals(pkg) ? 8 : 12;
        if (pax > maxPax) return "The " + pkg + " package is for up to " + maxPax + " people. Please choose a bigger package.";
        try {
            Date d = Date.valueOf(Auth.str(req, "date"));
            String t = Auth.str(req, "time");
            if (d.toLocalDate().isBefore(LocalDate.now())) return "BBQ date cannot be in the past.";
            if (bbqs.isDateTaken(d))
                return "Sorry, the BBQ is already booked on " + d.toLocalDate().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")) + ". Please choose another date.";
            // A stay that covers this date gets the BBQ added to its total; otherwise it is a BBQ-only booking.
            for (Reservation b : reservations.findBbqEligible(u.getId()))
                if (!"BBQ only".equals(b.getAccName()) && !d.before(b.getCheckIn()) && !d.after(b.getCheckOut())) { stay = b; break; }
            boolean added = stay != null;
            if (!added) stay = reservations.createBbqOnly(u.getId(), d, pax);
            bbqs.createAndAddToTotal(stay.getId(), pkg, d, Time.valueOf(t.length() == 5 ? t + ":00" : t), pax, price);
            req.setAttribute("redirect", "/bookings?bbq=" + (added ? "added" : "new"));
            return null;
        } catch (IllegalArgumentException e) {
            return "Choose a valid BBQ date and time.";
        }
    }
}
