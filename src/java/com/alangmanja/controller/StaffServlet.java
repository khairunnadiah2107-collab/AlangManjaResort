package com.alangmanja.controller;

import com.alangmanja.dao.ReportDA;
import com.alangmanja.dao.ReservationDA;
import com.alangmanja.model.Report;
import com.alangmanja.model.Reservation;
import com.alangmanja.util.Auth;
import java.io.IOException;
import java.nio.file.*;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/** Staff dashboard: statistics, approve or reject reservations, view receipts. */
@WebServlet("/staff")
public class StaffServlet extends HttpServlet {
    private final ReservationDA reservations = new ReservationDA();
    private final ReportDA reports = new ReportDA();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (Auth.staff(req, res) == null) return;
        try {
            Report report = reports.generateSummary();
            req.setAttribute("totalBookings", report.getTotalReservations());
            req.setAttribute("waiting", report.getWaitingReservations());
            req.setAttribute("totalUsers", report.getTotalCustomers());
            req.setAttribute("revenue", report.getRevenue());
            req.setAttribute("bookings", reservations.findAll());
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        req.getRequestDispatcher("/staff.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (Auth.staff(req, res) == null) return;
        try {
            int id = Auth.intParam(req, "id");
            if ("approve".equals(req.getParameter("decision"))) reservations.approve(id);
            else if ("reject".equals(req.getParameter("decision"))) reservations.reject(id);
            else if ("delete".equals(req.getParameter("decision"))) {
                Reservation r = reservations.findById(id);
                if (r != null) {
                    reservations.delete(id);
                    deleteReceiptFile(r.getReceipt());
                }
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        res.sendRedirect(req.getContextPath() + "/staff");
    }

    /** Removes the uploaded receipt picture from the receipts folder (same folder PaymentServlet saves to). */
    private void deleteReceiptFile(String name) {
        if (name == null || name.isEmpty()) return;
        try {
            Path dir = Paths.get(System.getProperty("user.home"), "AlangManjaReceipts");
            Path f = dir.resolve(name).normalize();
            if (f.startsWith(dir)) Files.deleteIfExists(f);
        } catch (IOException | InvalidPathException e) {
            // the reservation is already deleted; a leftover file is not worth failing the request
        }
    }
}
