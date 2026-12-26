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

/** Submit review. */
@WebServlet(urlPatterns = {"/review"})
public class ReviewHandler extends HttpServlet {
    private final ReservationDA reservations = new ReservationDA();
    private final ReviewDA reviews = new ReviewDA();

    private void show(HttpServletRequest req, HttpServletResponse res, Customer u) throws SQLException, ServletException, IOException {
        Reservation b = reservations.findById(Auth.intParam(req, "booking"));
        if (b == null || b.getCustomerId() != u.getId() || !"paid".equals(b.getPaymentStatus())) { res.sendRedirect(req.getContextPath() + "/bookings"); return; }
        req.setAttribute("b", b);
        req.setAttribute("existing", reviews.findByReservation(b.getId()));
        req.getRequestDispatcher("/ReviewForm.jsp").forward(req, res);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Customer u = Auth.customer(req, res);
        if (u == null) return;
        try { show(req, res, u); } catch (SQLException e) { throw new ServletException(e); }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Customer u = Auth.customer(req, res);
        if (u == null) return;
        req.setCharacterEncoding("UTF-8");
        try {
            String error = review(req, u);
            if (error == null) { res.sendRedirect(req.getContextPath() + "/bookings?reviewed=1"); return; }
            req.setAttribute("error", error);
            show(req, res, u);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private String review(HttpServletRequest req, Customer u) throws SQLException {
        Reservation b = reservations.findById(Auth.intParam(req, "booking"));
        int rating = Auth.intParam(req, "rating");
        String comment = Auth.str(req, "comment");
        if (b == null || b.getCustomerId() != u.getId() || !"paid".equals(b.getPaymentStatus())) return "Booking not found.";
        if (reviews.findByReservation(b.getId()) != null) return "You have already reviewed this booking.";
        if (rating < 1 || rating > 5) return "Please choose a star rating.";
        if (comment.isEmpty()) return "Please write a short comment.";
        reviews.create(u.getId(), b.getId(), rating, comment.length() > 500 ? comment.substring(0, 500) : comment);
        return null;
    }
}
