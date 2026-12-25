package com.alangmanja.controller;

import com.alangmanja.dao.BookingDAO;
import com.alangmanja.model.Booking;
import com.alangmanja.util.Auth;
import com.alangmanja.util.Flash;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/** Use case "Verify payment": see waiting receipts, open a receipt (/receipt), approve or reject. */
@WebServlet("/staff/payments")
public class StaffPaymentServlet extends HttpServlet {
    private final BookingDAO bookings = new BookingDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (Auth.staff(req, res) == null) return;
        try {
            List<Booking> waiting = new ArrayList<>(), checked = new ArrayList<>();
            for (Booking b : bookings.findAll()) {
                if ("under_review".equals(b.getStatus())) waiting.add(b);
                else if (b.getReceipt() != null && !b.getReceipt().isEmpty()) checked.add(b);
            }
            req.setAttribute("waiting", waiting);
            req.setAttribute("checked", checked);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        Flash.apply(req);
        req.getRequestDispatcher("/WEB-INF/staff/payments.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (Auth.staff(req, res) == null) return;
        try {
            Booking b = bookings.findById(Auth.intParam(req, "id"));
            String decision = Auth.str(req, "decision");
            if (b == null) {
                Flash.setError(req, "Reservation not found.");
            } else if ("approve".equals(decision) || "reject".equals(decision)) {
                int changed = "approve".equals(decision) ? bookings.approve(b.getId()) : bookings.reject(b.getId());
                if (changed == 0) Flash.setError(req, "Reservation " + b.getCode() + " was already processed, so nothing was changed.");
                else Flash.set(req, "Payment for " + b.getCode() + ("approve".equals(decision) ? " approved. The reservation is confirmed." : " rejected."));
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        res.sendRedirect(req.getContextPath() + "/staff/payments");
    }
}
