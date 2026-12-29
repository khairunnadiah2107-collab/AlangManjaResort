package com.alangmanja.controller;

import com.alangmanja.util.Auth;
import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import com.alangmanja.dao.ReportDA;
import com.alangmanja.dao.ReservationDA;

/** Generate reports. */
@WebServlet(urlPatterns = {"/staff/reports"})
public class ReportHandler extends HttpServlet {
    private final ReportDA reports = new ReportDA();
    private final ReservationDA reservations = new ReservationDA();

    @Override
        protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (Auth.staff(req, res) == null) return;
        String type = Auth.str(req, "type");
        try {
            if (type.equals("daily") || type.equals("monthly")) {
                LocalDate from, to;
                String label;
                try {
                    if (type.equals("daily")) {
                        from = LocalDate.parse(Auth.str(req, "date"));
                        to = from.plusDays(1);
                        label = "Daily report for " + from.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                    } else {
                        YearMonth ym = YearMonth.parse(Auth.str(req, "month"));
                        from = ym.atDay(1);
                        to = ym.plusMonths(1).atDay(1);
                        label = "Monthly report for " + ym.getMonth() + " " + ym.getYear();
                    }
                } catch (DateTimeParseException e) {
                    throw new IllegalArgumentException("Please choose a valid " + (type.equals("daily") ? "date" : "month") + " for the report.");
                }
                Date f = Date.valueOf(from), t = Date.valueOf(to);
                req.setAttribute("label", label);
                req.setAttribute("sum", reports.summary(f, t));
                req.setAttribute("byAcc", reports.byAccommodation(f, t));
                req.setAttribute("rows", reservations.findByCheckInBetween(f, t));
                req.setAttribute("generated", true);
            }
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        req.getRequestDispatcher("/WEB-INF/staff/ReportForm.jsp").forward(req, res);
    }
}
