package com.alangmanja.controller;

import com.alangmanja.dao.BookingDAO;
import com.alangmanja.model.*;
import com.alangmanja.util.Auth;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/** Receipt upload (/payment) and receipt download for the owner or admin (/receipt). */
@WebServlet(urlPatterns = {"/payment", "/receipt"})
@MultipartConfig(maxFileSize = 5 * 1024 * 1024)
public class PaymentServlet extends HttpServlet {
    private final BookingDAO bookings = new BookingDAO();
    private static final Path DIR = Paths.get(System.getProperty("user.home"), "AlangManjaReceipts");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        User u = Auth.user(req);
        if (u == null) { res.sendRedirect(req.getContextPath() + "/login.jsp"); return; }
        try {
            Booking b = bookings.findById(Auth.intParam(req, "id"));
            if (b == null || (!u.isAdmin() && b.getUserId() != u.getId())) { res.sendRedirect(req.getContextPath() + "/bookings"); return; }
            if ("/receipt".equals(req.getServletPath())) { sendReceipt(b, res); return; }
            req.setAttribute("b", b);
            req.getRequestDispatcher("/payment.jsp").forward(req, res);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        User u = Auth.customer(req, res);
        if (u == null) return;
        try {
            Booking b = bookings.findById(Auth.intParam(req, "id"));
            if (b == null || b.getUserId() != u.getId() || !"unpaid".equals(b.getPaymentStatus()) || b.isClosed()) {
                res.sendRedirect(req.getContextPath() + "/bookings");
                return;
            }
            Part part = req.getPart("receipt");
            String ext = part == null ? "" : part.getSubmittedFileName().replaceAll("^.*\\.", "").toLowerCase();
            if (part == null || part.getSize() == 0) req.setAttribute("error", "Please select your receipt file first.");
            else if (!ext.matches("jpg|jpeg|png|pdf")) req.setAttribute("error", "Receipt must be a jpg, png or pdf file.");
            if (req.getAttribute("error") != null) {
                req.setAttribute("b", b);
                req.getRequestDispatcher("/payment.jsp").forward(req, res);
                return;
            }
            Files.createDirectories(DIR);
            String name = b.getCode() + "." + ext;
            // Copy the upload ourselves: Part.write() mishandles absolute Windows paths on GlassFish.
            try (InputStream in = part.getInputStream()) {
                Files.copy(in, DIR.resolve(name), StandardCopyOption.REPLACE_EXISTING);
            }
            bookings.submitPayment(b.getId(), name);
            res.sendRedirect(req.getContextPath() + "/bookings?paid=1");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void sendReceipt(Booking b, HttpServletResponse res) throws IOException {
        Path f = b.getReceipt() == null ? null : DIR.resolve(b.getReceipt()).normalize();
        if (f == null || !f.startsWith(DIR) || !Files.exists(f)) { res.sendError(404, "This booking has no receipt yet."); return; }
        String n = f.toString().toLowerCase();
        res.setContentType(n.endsWith(".pdf") ? "application/pdf" : n.endsWith(".png") ? "image/png" : "image/jpeg");
        Files.copy(f, res.getOutputStream());
    }
}
