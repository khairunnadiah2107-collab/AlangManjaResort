package com.alangmanja.controller;

import com.alangmanja.dao.PaymentDA;
import com.alangmanja.dao.ReservationDA;
import com.alangmanja.model.*;
import com.alangmanja.util.Auth;
import com.alangmanja.util.Flash;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/** Payment, receipts and payment verification. */
@WebServlet(urlPatterns = {"/payment", "/receipt", "/staff/payments"})
@MultipartConfig(maxFileSize = 5 * 1024 * 1024)
public class PaymentHandler extends HttpServlet {
    private final ReservationDA reservations = new ReservationDA();
    private final PaymentDA payments = new PaymentDA();
    private static final Path DIR = Paths.get(System.getProperty("user.home"), "AlangManjaReceipts");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String path = req.getServletPath();
        if (path.equals("/staff/payments")) { showWaiting(req, res); return; }
        showPayment(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String path = req.getServletPath();
        if (path.equals("/staff/payments")) { verify(req, res); return; }
        pay(req, res);
    }

        private void showPayment(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Customer c = Auth.getCustomer(req);
        Staff a = Auth.getStaff(req);
        if (c == null && a == null) { res.sendRedirect(req.getContextPath() + "/AuthForm.jsp"); return; }
        try {
            Reservation r = reservations.findById(Auth.intParam(req, "id"));
            if (r == null || (a == null && r.getCustomerId() != c.getId())) { res.sendRedirect(req.getContextPath() + "/bookings"); return; }
            if ("/receipt".equals(req.getServletPath())) { sendReceipt(r, res); return; }
            req.setAttribute("b", r);
            req.getRequestDispatcher("/PaymentForm.jsp").forward(req, res);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

        private void pay(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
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
                req.getRequestDispatcher("/PaymentForm.jsp").forward(req, res);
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

        private void showWaiting(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (Auth.staff(req, res) == null) return;
        try {
            List<Reservation> waiting = new ArrayList<>(), checked = new ArrayList<>();
            for (Reservation b : reservations.findAll()) {
                if ("under_review".equals(b.getStatus())) waiting.add(b);
                else if (b.getReceipt() != null && !b.getReceipt().isEmpty()) checked.add(b);
            }
            req.setAttribute("waiting", waiting);
            req.setAttribute("checked", checked);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        Flash.apply(req);
        req.getRequestDispatcher("/WEB-INF/staff/VerifyPaymentForm.jsp").forward(req, res);
    }

        private void verify(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (Auth.staff(req, res) == null) return;
        try {
            Reservation b = reservations.findById(Auth.intParam(req, "id"));
            String decision = Auth.str(req, "decision");
            if (b == null) {
                Flash.setError(req, "Reservation not found.");
            } else if ("approve".equals(decision) || "reject".equals(decision)) {
                int changed = "approve".equals(decision) ? reservations.approve(b.getId()) : reservations.reject(b.getId());
                if (changed == 0) Flash.setError(req, "Reservation " + b.getCode() + " was already processed, so nothing was changed.");
                else Flash.set(req, "Payment for " + b.getCode() + ("approve".equals(decision) ? " approved. The reservation is confirmed." : " rejected."));
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        res.sendRedirect(req.getContextPath() + "/staff/payments");
    }
}
