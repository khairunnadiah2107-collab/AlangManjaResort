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

/** Customer extras: BBQ booking, lost and found, reviews, profile. */
@WebServlet(urlPatterns = {"/bbq", "/lostfound", "/review", "/profile"})
public class ServicesServlet extends HttpServlet {
    private final BookingDAO bookings = new BookingDAO();
    private final ExtrasDAO extras = new ExtrasDAO();
    private final UserDAO users = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        User u = Auth.customer(req, res);
        if (u == null) return;
        try { show(req, res, u); } catch (SQLException e) { throw new ServletException(e); }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        User u = Auth.customer(req, res);
        if (u == null) return;
        req.setCharacterEncoding("UTF-8");
        try {
            String page = req.getServletPath().substring(1), error = null, done = null;
            switch (page) {
                case "bbq": error = bbq(req, u); done = "BBQ booked successfully!"; break;
                case "lostfound": error = lostFound(req, u); done = "Report submitted successfully!"; break;
                case "profile": error = profile(req, u); done = "Profile updated successfully!"; break;
                case "review":
                    error = review(req, u);
                    if (error == null) { res.sendRedirect(req.getContextPath() + "/bookings?reviewed=1"); return; }
                    break;
                default:
            }
            if (error == null) req.setAttribute("done", done); else req.setAttribute("error", error);
            show(req, res, u);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void show(HttpServletRequest req, HttpServletResponse res, User u) throws SQLException, ServletException, IOException {
        String page = req.getServletPath().substring(1);
        switch (page) {
            case "bbq":
                req.setAttribute("eligible", bookings.findBbqEligible(u.getId()));
                req.setAttribute("bbqList", extras.findBbqByUser(u.getId()));
                break;
            case "lostfound":
                req.setAttribute("reports", extras.findLostFoundByUser(u.getId()));
                break;
            case "profile":
                req.setAttribute("me", users.findById(u.getId()));
                break;
            case "review":
                Booking b = bookings.findById(Auth.intParam(req, "booking"));
                if (b == null || b.getUserId() != u.getId() || !"paid".equals(b.getPaymentStatus())) { res.sendRedirect(req.getContextPath() + "/bookings"); return; }
                req.setAttribute("b", b);
                req.setAttribute("existing", extras.findReviewByBooking(b.getId()));
                break;
            default:
        }
        req.getRequestDispatcher("/" + page + ".jsp").forward(req, res);
    }

    private String bbq(HttpServletRequest req, User u) throws SQLException {
        String pkg = Auth.str(req, "pkg");
        double price = "Standard".equals(pkg) ? 30 : "Premium".equals(pkg) ? 50 : "Deluxe".equals(pkg) ? 80 : 0;
        int pax = Auth.intParam(req, "pax"), bookingId = Auth.intParam(req, "bookingId");
        boolean mine = false;
        for (Booking b : bookings.findBbqEligible(u.getId())) if (b.getId() == bookingId) mine = true;
        if (!mine) return "You need a confirmed booking to add BBQ.";
        if (price == 0) return "Choose a BBQ package.";
        if (pax < 1 || pax > 12) return "Number of people must be between 1 and 12.";
        try {
            Date d = Date.valueOf(Auth.str(req, "date"));
            String t = Auth.str(req, "time");
            if (d.toLocalDate().isBefore(LocalDate.now())) return "BBQ date cannot be in the past.";
            extras.createBbq(bookingId, pkg, d, Time.valueOf(t.length() == 5 ? t + ":00" : t), pax, price);
            return null;
        } catch (IllegalArgumentException e) {
            return "Choose a valid BBQ date and time.";
        }
    }

    private String lostFound(HttpServletRequest req, User u) throws SQLException {
        String item = Auth.str(req, "item"), desc = Auth.str(req, "description"), where = Auth.str(req, "location");
        if (item.isEmpty() || desc.isEmpty() || where.isEmpty()) return "Please fill in all fields.";
        try {
            Date d = Date.valueOf(Auth.str(req, "date"));
            if (d.toLocalDate().isAfter(LocalDate.now())) return "Date lost cannot be in the future.";
            extras.createLostFound(u.getId(), item, desc, d, where);
            return null;
        } catch (IllegalArgumentException e) {
            return "Please choose the date lost.";
        }
    }

    private String review(HttpServletRequest req, User u) throws SQLException {
        Booking b = bookings.findById(Auth.intParam(req, "booking"));
        int rating = Auth.intParam(req, "rating");
        String comment = Auth.str(req, "comment");
        if (b == null || b.getUserId() != u.getId() || !"paid".equals(b.getPaymentStatus())) return "Booking not found.";
        if (extras.findReviewByBooking(b.getId()) != null) return "You have already reviewed this booking.";
        if (rating < 1 || rating > 5) return "Please choose a star rating.";
        if (comment.isEmpty()) return "Please write a short comment.";
        extras.createReview(u.getId(), b.getId(), rating, comment.length() > 500 ? comment.substring(0, 500) : comment);
        return null;
    }

    private String profile(HttpServletRequest req, User u) throws SQLException {
        String name = Auth.str(req, "name"), phone = Auth.str(req, "phone"), email = Auth.str(req, "email");
        if (name.isEmpty() || phone.isEmpty() || email.isEmpty()) return "Please fill in all fields.";
        if (!phone.matches("\\d{9,11}")) return "Phone number must be 9 to 11 digits.";
        if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) return "Enter a valid email address.";
        if (users.emailTaken(email, u.getId())) return "Email already used by another account!";
        users.updateProfile(u.getId(), name, phone, email);
        req.getSession().setAttribute("user", users.findById(u.getId()));
        return null;
    }
}
