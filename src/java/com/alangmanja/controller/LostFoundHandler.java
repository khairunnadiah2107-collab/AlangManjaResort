package com.alangmanja.controller;

import com.alangmanja.dao.*;
import com.alangmanja.model.*;
import com.alangmanja.util.Auth;
import com.alangmanja.util.Flash;
import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/** Submit and manage lost and found reports. */
@WebServlet(urlPatterns = {"/lostfound", "/staff/lostfound"})
public class LostFoundHandler extends HttpServlet {
    private final LostFoundReportDA lostFoundReports = new LostFoundReportDA();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String path = req.getServletPath();
        if (path.startsWith("/staff")) { manage(req, res); return; }
        report(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String path = req.getServletPath();
        if (path.startsWith("/staff")) { update(req, res); return; }
        report(req, res);
    }

    private void report(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Customer u = Auth.customer(req, res);
        if (u == null) return;
        try {
            if ("POST".equals(req.getMethod())) {
                req.setCharacterEncoding("UTF-8");
                String error = lostFound(req, u);
                if (error != null) req.setAttribute("error", error);
                else req.setAttribute("done", "Report submitted successfully!");
            }
            req.setAttribute("today", java.time.LocalDate.now().toString());
            req.setAttribute("reports", lostFoundReports.findByCustomer(u.getId()));
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        req.getRequestDispatcher("/LostAndFoundForm.jsp").forward(req, res);
    }

    private String lostFound(HttpServletRequest req, Customer u) throws SQLException {
        String item = Auth.str(req, "item"), desc = Auth.str(req, "description"), where = Auth.str(req, "location");
        if (item.isEmpty() || desc.isEmpty() || where.isEmpty()) return "Please fill in all fields.";
        try {
            Date d = Date.valueOf(Auth.str(req, "date"));
            if (d.toLocalDate().isAfter(LocalDate.now())) return "Date lost cannot be in the future.";
            lostFoundReports.create(u.getId(), item, desc, d, where);
            return null;
        } catch (IllegalArgumentException e) {
            return "Please choose the date lost.";
        }
    }

        private void manage(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (Auth.staff(req, res) == null) return;
        try {
            req.setAttribute("reports", lostFoundReports.findAllLostFound());
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        Flash.apply(req);
        req.getRequestDispatcher("/WEB-INF/staff/lostfound.jsp").forward(req, res);
    }

        private void update(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (Auth.staff(req, res) == null) return;
        String status = Auth.str(req, "status");
        try {
            if (status.matches("pending|found|returned|closed")) {
                if (lostFoundReports.updateLostFoundStatus(Auth.intParam(req, "id"), status) == 0) Flash.setError(req, "Report not found.");
                else Flash.set(req, "Report status changed to " + status + ".");
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        res.sendRedirect(req.getContextPath() + "/staff/lostfound");
    }
}
