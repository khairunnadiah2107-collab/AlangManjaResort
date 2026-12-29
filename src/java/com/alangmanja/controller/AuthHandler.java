package com.alangmanja.controller;

import com.alangmanja.dao.*;
import com.alangmanja.dao.CustomerDA;
import com.alangmanja.dao.ReportDA;
import com.alangmanja.dao.ReservationDA;
import com.alangmanja.dao.StaffDA;
import com.alangmanja.model.*;
import com.alangmanja.model.Customer;
import com.alangmanja.model.Report;
import com.alangmanja.model.Staff;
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

/** Login, logout, dashboards and profile. */
@WebServlet(urlPatterns = {"/auth", "/dashboard", "/staff", "/profile"})
public class AuthHandler extends HttpServlet {
    private final CustomerDA customers = new CustomerDA();
    private final StaffDA staff = new StaffDA();
    private final ReservationDA reservations = new ReservationDA();
    private final ReportDA reports = new ReportDA();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String path = req.getServletPath();
        if (path.equals("/dashboard")) { dashboard(req, res); return; }
        if (path.equals("/staff")) { staffDashboard(req, res); return; }
        if (path.equals("/profile")) { showProfile(req, res); return; }
        logout(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String path = req.getServletPath();
        if (path.equals("/profile")) { showProfile(req, res); return; }
        login(req, res);
    }

        private void logout(HttpServletRequest req,
                         HttpServletResponse res) throws IOException {

        HttpSession session = req.getSession(false);

        if (session != null) {
            session.invalidate();
        }

        res.sendRedirect(
                req.getContextPath() + "/AuthForm.jsp?loggedout=1"
        );
    }

    private void dashboard(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (Auth.customer(req, res) == null) return;
        req.getRequestDispatcher("/dashboard.jsp").forward(req, res);
    }

        private void staffDashboard(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (Auth.staff(req, res) == null) return;
        try {
            Report report = reports.generateSummary();
            req.setAttribute("totalBookings", report.getTotalReservations());
            req.setAttribute("waiting", report.getWaitingReservations());
            req.setAttribute("totalUsers", report.getTotalCustomers());
            req.setAttribute("revenue", report.getRevenue());
            req.setAttribute("toVerify", reservations.countUnderReview());
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        Flash.apply(req);
        req.getRequestDispatcher("/staff.jsp").forward(req, res);
    }

    private void showProfile(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Customer u = Auth.customer(req, res);
        if (u == null) return;
        try {
            if ("POST".equals(req.getMethod())) {
                req.setCharacterEncoding("UTF-8");
                String error = profile(req, u);
                if (error != null) req.setAttribute("error", error);
                else req.setAttribute("done", "Profile updated successfully!");
            }
            req.setAttribute("me", customers.findById(u.getId()));
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        req.getRequestDispatcher("/profile.jsp").forward(req, res);
    }

    private String profile(HttpServletRequest req, Customer u) throws SQLException {
        String name = Auth.str(req, "name"), phone = Auth.str(req, "phone"), email = Auth.str(req, "email");
        if (name.isEmpty() || phone.isEmpty() || email.isEmpty()) return "Please fill in all fields.";
        if (!phone.matches("\\d{9,11}")) return "Phone number must be 9 to 11 digits.";
        if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) return "Enter a valid email address.";
        if (customers.emailTaken(email, u.getId())) return "Email already used by another account!";
        customers.updateProfile(u.getId(), name, phone, email);
        req.getSession().setAttribute("user", customers.findById(u.getId()));
        return null;
    }

        private void login(HttpServletRequest req,
                          HttpServletResponse res)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String action = Auth.str(req, "action");

        try {

            if ("staff".equals(action)) {
                loginStaff(req, res);

            } else {
                loginCustomer(req, res);
            }

        } catch (SQLException e) {
            throw new ServletException("Authentication database error.", e);
        }
    }

    private void loginCustomer(HttpServletRequest req,
                               HttpServletResponse res)
            throws SQLException, ServletException, IOException {

        String email = Auth.str(req, "email");
        String password = Auth.str(req, "password");

        Customer customer = null;

        if (!email.isEmpty() && !password.isEmpty()) {
            customer = customers.login(email, password);
        }

        if (customer == null) {
            req.setAttribute(
                    "error",
                    "Invalid customer email or password."
            );

            req.getRequestDispatcher("/AuthForm.jsp")
                    .forward(req, res);
            return;
        }

        startSession(req, customer);

        res.sendRedirect(req.getContextPath() + "/dashboard");
    }

    private void loginStaff(HttpServletRequest req,
                            HttpServletResponse res)
            throws SQLException, ServletException, IOException {

        String email = Auth.str(req, "staffEmail");
        String password = Auth.str(req, "password");

        Staff staffMember = null;

        if (!email.isEmpty() && !password.isEmpty()) {
            staffMember = staff.login(email, password);
        }

        if (staffMember == null) {
            req.setAttribute(
                    "staffError",
                    "Invalid staff email or password."
            );

            req.getRequestDispatcher("/AuthForm.jsp")
                    .forward(req, res);
            return;
        }

        startSession(req, staffMember);

        res.sendRedirect(req.getContextPath() + "/staff");
    }

    private void startSession(HttpServletRequest req, Object user) {

        HttpSession oldSession = req.getSession(false);

        if (oldSession != null) {
            oldSession.invalidate();
        }

        HttpSession newSession = req.getSession(true);

        newSession.setAttribute("user", user);
    }
}
