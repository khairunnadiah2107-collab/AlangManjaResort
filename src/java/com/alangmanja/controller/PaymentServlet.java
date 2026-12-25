package com.alangmanja.controller;

import com.alangmanja.dao.PaymentDA;
import com.alangmanja.dao.ReservationDA;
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

/** Receipt upload (/payment) and receipt download for the owner or staff (/receipt). */
@WebServlet(urlPatterns = {"/payment", "/receipt"})
@MultipartConfig(maxFileSize = 5 * 1024 * 1024)
public class PaymentServlet extends HttpServlet {
    private final ReservationDA reservations = new ReservationDA();
    private final PaymentDA payments = new PaymentDA();
    private static final Path DIR = Paths.get(System.getProperty("user.home"), "AlangManjaReceipts");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Customer c = Auth.getCustomer(req);
        Staff a = Auth.getStaff(req);
        if (c == null && a == null) { res.sendRedirect(req.getContextPath() + "/authForm.jsp"); return; }
        try {
            Reservation r = reservations.findById(Auth.intParam(req, "id"));
            if (r == null || (a == null && r.getCustomerId() != c.getId())) { res.sendRedirect(req.getContextPath() + "/bookings"); return; }
            if ("/receipt".equals(req.getServletPath())) { sendReceipt(r, res); return; }
            req.setAttribute("b", r);
            req.getRequestDispatcher("/paymentForm.jsp").forward(req, res);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Customer c = Auth.customer(req, res);
        if (c == null) return;
        try {
            Reservation r = reservations.findById(Auth.intParam(req, "id"));
            if (r == null || r.getCustomerId() != c.getId() || !"unpaid".equals(r.getPaymentStatus()) || r.isClosed()) {
                res.sendRedirect(req.getContextPath() + "/bookings");
                return;
            }
            Part part = req.getPart("receipt");
            String ext = part == null ? "" : part.getSubmittedFileName().replaceAll("^.*\\.", "").toLowerCase();
            if (part == null || part.getSize() == 0) req.setAttribute("error", "Please select your receipt file first.");
            else if (!ext.matches("jpg|jpeg|png|pdf")) req.setAttribute("error", "Receipt must be a jpg, png or pdf file.");
            if (req.getAttribute("error") != null) {
                req.setAttribute("b", r);
                req.getRequestDispatcher("/paymentForm.jsp").forward(req, res);
                return;
            }
            Files.createDirectories(DIR);
            String name = r.getCode() + "." + ext;
            // Copy the upload ourselves: Part.write() mishandles absolute Windows paths on GlassFish.
            try (InputStream in = part.getInputStream()) {
                Files.copy(in, DIR.resolve(name), StandardCopyOption.REPLACE_EXISTING);
            }
            payments.submitReceipt(r.getId(), name);
            res.sendRedirect(req.getContextPath() + "/bookings?paid=1");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void sendReceipt(Reservation r, HttpServletResponse res) throws IOException {
        Path f = r.getReceipt() == null ? null : DIR.resolve(r.getReceipt()).normalize();
        if (f == null || !f.startsWith(DIR) || !Files.exists(f)) { res.sendError(404, "This booking has no receipt yet."); return; }
        String n = f.toString().toLowerCase();
        res.setContentType(n.endsWith(".pdf") ? "application/pdf" : n.endsWith(".png") ? "image/png" : "image/jpeg");
        Files.copy(f, res.getOutputStream());
    }
}
