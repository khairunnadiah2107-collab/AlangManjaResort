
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
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/auth")
public class AuthServlet extends HttpServlet {

    private static final String EMAIL =
            "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$";

    private final CustomerDA customers = new CustomerDA();
    private final StaffDA staff = new StaffDA();

    // LOGOUT
    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse res) throws IOException {

        HttpSession session = req.getSession(false);

        if (session != null) {
            session.invalidate();
        }

        res.sendRedirect(
                req.getContextPath() + "/authForm.jsp?loggedout=1"
        );
    }

    // LOGIN AND REGISTRATION
    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse res)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String action = Auth.str(req, "action");

        try {

            if ("register".equals(action)) {
                registerCustomer(req, res);

            } else if ("registerStaff".equals(action)) {
                registerStaff(req, res);

            } else if ("staff".equals(action)) {
                loginStaff(req, res);

            } else {
                loginCustomer(req, res);
            }

        } catch (SQLException e) {
            throw new ServletException("Authentication database error.", e);
        }
    }

    // CUSTOMER LOGIN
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

            req.getRequestDispatcher("/authForm.jsp")
                    .forward(req, res);
            return;
        }

        startSession(req, customer);

        res.sendRedirect(req.getContextPath() + "/dashboard");
    }

    // STAFF LOGIN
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

            req.getRequestDispatcher("/authForm.jsp")
                    .forward(req, res);
            return;
        }

        startSession(req, staffMember);

        res.sendRedirect(req.getContextPath() + "/staff");
    }

    // CREATE SESSION
    private void startSession(HttpServletRequest req, Object user) {

        HttpSession oldSession = req.getSession(false);

        if (oldSession != null) {
            oldSession.invalidate();
        }

        HttpSession newSession = req.getSession(true);

        newSession.setAttribute("user", user);
    }

    // CUSTOMER REGISTRATION
    private void registerCustomer(HttpServletRequest req,
                                  HttpServletResponse res)
            throws SQLException, ServletException, IOException {

        String name = Auth.str(req, "name");
        String ic = Auth.str(req, "ic");
        String phone = Auth.str(req, "phone");
        String email = Auth.str(req, "email");
        String password = Auth.str(req, "password");

        String error = null;

        if (name.isEmpty() || ic.isEmpty() ||
                phone.isEmpty() || email.isEmpty() ||
                password.isEmpty()) {

            error = "Please fill in all fields.";

        } else if (!ic.matches("\\d{12}")) {

            error = "IC number must contain 12 digits.";

        } else if (!phone.matches("\\d{9,11}")) {

            error = "Phone number must contain 9 to 11 digits.";

        } else if (!email.matches(EMAIL)) {

            error = "Enter a valid email address.";

        } else if (password.length() < 6) {

            error = "Password must be at least 6 characters.";

        } else if (customers.emailTaken(email, 0)) {

            error = "Email is already registered.";

        }

        if (error != null) {

            req.setAttribute("error", error);

            req.getRequestDispatcher("/registerForm.jsp")
                    .forward(req, res);
            return;
        }

        customers.create(name, ic, phone, email, password);

        res.sendRedirect(
                req.getContextPath() +
                "/authForm.jsp?registered=customer"
        );
    }

// STAFF REGISTRATION
private void registerStaff(HttpServletRequest req,
                           HttpServletResponse res)
        throws SQLException, ServletException, IOException {

    // Only the first staff account is open; after that a staff member must be logged in.
    if (!staff.isNoStaff() && Auth.getStaff(req) == null) {
        res.sendError(HttpServletResponse.SC_FORBIDDEN,
                "Only existing staff can register new staff.");
        return;
    }

    String name = Auth.str(req, "staffName");
    String ic = Auth.str(req, "staffIc");
    String phone = Auth.str(req, "staffPhone");
    String email = Auth.str(req, "staffEmail");
    String password = Auth.str(req, "staffPassword");

    String error = null;

    if (name.isEmpty() || ic.isEmpty() || phone.isEmpty()
            || email.isEmpty() || password.isEmpty()) {
        error = "Please fill in all fields.";
    } else if (!ic.matches("\\d{12}")) {
        error = "IC number must contain 12 digits.";
    } else if (!phone.matches("\\d{9,11}")) {
        error = "Phone number must contain 9 to 11 digits.";
    } else if (!email.matches(EMAIL)) {
        error = "Enter a valid email address.";
    } else if (password.length() < 6) {
        error = "Password must be at least 6 characters.";
    } else if (staff.emailTaken(email)) {
        error = "Email is already registered.";
    }

    if (error != null) {
        req.setAttribute("staffError", error);
        req.getRequestDispatcher("/registerForm.jsp").forward(req, res);
        return;
    }

    staff.create(name, ic, phone, email, password);

    String next = Auth.getStaff(req) != null
            ? "/staff"
            : "/authForm.jsp?registered=staff";
    res.sendRedirect(req.getContextPath() + next);
}
}
