package com.alangmanja.controller;

import com.alangmanja.dao.StaffDA;
import com.alangmanja.dao.CustomerDA;
import com.alangmanja.model.Staff;
import com.alangmanja.model.Customer;
import com.alangmanja.util.Auth;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/**
 * Registration, login and logout for both customers and staff.
 * The "action" form field says what to do:
 *   register       = customer registration     registerStaff = staff registration
 *   customer       = customer login (email)    staff         = staff login (email)
 * Both account types are saved in the USERS table: ROLE = 'CUSTOMER' or ROLE = 'STAFF'.
 */
@WebServlet("/auth")
public class AuthServlet extends HttpServlet {
    private static final String EMAIL = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$";

    private final CustomerDA customers = new CustomerDA();
    private final StaffDA staff = new StaffDA();

    /** Logout. */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        HttpSession s = req.getSession(false);
        if (s != null) s.invalidate();
        res.sendRedirect(req.getContextPath() + "/login.jsp?loggedout=1");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = Auth.str(req, "action");
        try {
            if ("register".equals(action)) registerCustomer(req, res);
            else if ("registerStaff".equals(action)) registerStaff(req, res);
            else if ("staff".equals(action)) loginStaff(req, res);
            else loginCustomer(req, res);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    // ---------------- login ----------------

    private void loginCustomer(HttpServletRequest req, HttpServletResponse res) throws SQLException, ServletException, IOException {
        String email = Auth.str(req, "email"), pw = Auth.str(req, "password");
        Customer c = email.isEmpty() || pw.isEmpty() ? null : customers.login(email, pw);
        if (c == null) {
            req.setAttribute("error", "Invalid customer email or password.");
            req.getRequestDispatcher("/login.jsp").forward(req, res);
            return;
        }
        startSession(req, c);
        res.sendRedirect(req.getContextPath() + "/dashboard");
    }

    private void loginStaff(HttpServletRequest req, HttpServletResponse res) throws SQLException, ServletException, IOException {
        String email = Auth.str(req, "staffEmail"), pw = Auth.str(req, "password");
        Staff a = email.isEmpty() || pw.isEmpty() ? null : staff.login(email, pw);
        if (a == null) {
            req.setAttribute("staffError", "Invalid staff email or password.");
            req.getRequestDispatcher("/login.jsp").forward(req, res);
            return;
        }
        startSession(req, a);
        res.sendRedirect(req.getContextPath() + "/staff");
    }

    /** Starts a fresh session and keeps the logged-in Customer or Staff in it. */
    private void startSession(HttpServletRequest req, Object user) {
        HttpSession old = req.getSession(false);
        if (old != null) old.invalidate();
        req.getSession(true).setAttribute("user", user);
    }

    // ---------------- registration ----------------

    private void registerCustomer(HttpServletRequest req, HttpServletResponse res) throws SQLException, ServletException, IOException {
        String name = Auth.str(req, "name"), ic = Auth.str(req, "ic"), phone = Auth.str(req, "phone"),
               email = Auth.str(req, "email"), pw = Auth.str(req, "password");
        String error = null;
        if (name.isEmpty() || ic.isEmpty() || phone.isEmpty() || email.isEmpty() || pw.isEmpty()) error = "Please fill in all fields.";
        else if (!ic.matches("\\d{12}")) error = "IC number must be 12 digits, without dashes.";
        else if (!phone.matches("\\d{9,11}")) error = "Phone number must be 9 to 11 digits.";
        else if (!email.matches(EMAIL)) error = "Enter a valid email address.";
        else if (pw.length() < 6) error = "Password must be at least 6 characters.";
        else if (customers.emailTaken(email, 0)) error = "That email is already registered. Log in instead.";
        if (error != null) {
            req.setAttribute("error", error);
            req.getRequestDispatcher("/register.jsp").forward(req, res);
            return;
        }
        customers.create(name, ic, phone, email, pw);
        res.sendRedirect(req.getContextPath() + "/login.jsp?registered=customer");
    }

    private void registerStaff(HttpServletRequest req, HttpServletResponse res) throws SQLException, ServletException, IOException {
        String name = Auth.str(req, "staffName"), ic = Auth.str(req, "staffIc"), phone = Auth.str(req, "staffPhone"),
               email = Auth.str(req, "staffEmail"), pw = Auth.str(req, "staffPassword");
        String error = null;
        if (name.isEmpty() || ic.isEmpty() || phone.isEmpty() || email.isEmpty() || pw.isEmpty()) error = "Please fill in all fields.";
        else if (!ic.matches("\\d{12}")) error = "IC number must be 12 digits, without dashes.";
        else if (!phone.matches("\\d{9,11}")) error = "Phone number must be 9 to 11 digits.";
        else if (!email.matches(EMAIL)) error = "Enter a valid email address.";
        else if (pw.length() < 6) error = "Password must be at least 6 characters.";
        else if (staff.emailTaken(email)) error = "That email is already registered. Log in instead.";
        if (error != null) {
            req.setAttribute("staffError", error);
            req.getRequestDispatcher("/register.jsp").forward(req, res);
            return;
        }
        staff.create(name, ic, phone, email, pw);
        res.sendRedirect(req.getContextPath() + "/login.jsp?registered=staff");
    }
}