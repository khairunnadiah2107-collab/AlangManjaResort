package com.alangmanja.controller;

import com.alangmanja.dao.BookingDAO;
import com.alangmanja.dao.UserDAO;
import com.alangmanja.util.Auth;
import com.alangmanja.model.Booking;
import java.io.IOException;
import java.nio.file.*;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/** Admin dashboard: statistics, approve or reject bookings, view receipts. */
@WebServlet("/admin")
public class AdminServlet extends HttpServlet {
    private final BookingDAO bookings = new BookingDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (Auth.admin(req, res) == null) return;
        try {
            req.setAttribute("totalBookings", bookings.countAll());
            req.setAttribute("waiting", bookings.countWaiting());
            req.setAttribute("totalUsers", new UserDAO().count());
            req.setAttribute("revenue", bookings.revenue());
            req.setAttribute("bookings", bookings.findAll());
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        req.getRequestDispatcher("/admin.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (Auth.admin(req, res) == null) return;
        try {
            int id = Auth.intParam(req, "id");
            if ("approve".equals(req.getParameter("decision"))) bookings.approve(id);
            else if ("reject".equals(req.getParameter("decision"))) bookings.reject(id);
            else if ("delete".equals(req.getParameter("decision"))) {
                Booking b = bookings.findById(id);
                if (b != null) {
                    bookings.delete(id);
                    deleteReceiptFile(b.getReceipt());
                }
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        res.sendRedirect(req.getContextPath() + "/admin");
    }

    /** Removes the uploaded receipt picture from the receipts folder (same folder PaymentServlet saves to). */
    private void deleteReceiptFile(String name) {
        if (name == null || name.isEmpty()) return;
        try {
            Path dir = Paths.get(System.getProperty("user.home"), "AlangManjaReceipts");
            Path f = dir.resolve(name).normalize();
            if (f.startsWith(dir)) Files.deleteIfExists(f);
        } catch (IOException | InvalidPathException e) {
            // the booking is already deleted; a leftover file is not worth failing the request
        }
    }
}
