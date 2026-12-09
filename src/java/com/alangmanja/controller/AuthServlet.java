package com.alangmanja.controller;

import com.alangmanja.dao.UserDAO;
import com.alangmanja.model.User;
import com.alangmanja.util.Auth;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/auth")
public class AuthServlet extends HttpServlet {
    private final UserDAO users = new UserDAO();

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
            if ("register".equals(action)) register(req, res);
            else login(req, res, "admin".equals(action));
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void login(HttpServletRequest req, HttpServletResponse res, boolean admin) throws SQLException, ServletException, IOException {
        String id = Auth.str(req, admin ? "username" : "email"), pw = Auth.str(req, "password");
        User u = id.isEmpty() || pw.isEmpty() ? null : admin ? users.loginAdmin(id, pw) : users.loginCustomer(id, pw);
        if (u == null) {
            req.setAttribute(admin ? "adminError" : "error", admin ? "Invalid admin username or password." : "Invalid customer email or password.");
            req.getRequestDispatcher("/login.jsp").forward(req, res);
            return;
        }
        HttpSession old = req.getSession(false);
        if (old != null) old.invalidate();
        req.getSession(true).setAttribute("user", u);
        res.sendRedirect(req.getContextPath() + (admin ? "/admin" : "/dashboard"));
    }

    private void register(HttpServletRequest req, HttpServletResponse res) throws SQLException, ServletException, IOException {
        String name = Auth.str(req, "name"), ic = Auth.str(req, "ic"), phone = Auth.str(req, "phone"), email = Auth.str(req, "email"), pw = Auth.str(req, "password");
        String error = null;
        if (name.isEmpty() || ic.isEmpty() || phone.isEmpty() || email.isEmpty()) error = "Please fill in all fields.";
        else if (!ic.matches("\\d{12}")) error = "IC number must be 12 digits, without dashes.";
        else if (!phone.matches("\\d{9,11}")) error = "Phone number must be 9 to 11 digits.";
        else if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) error = "Enter a valid email address.";
        else if (pw.length() < 6) error = "Password must be at least 6 characters.";
        else if (users.emailTaken(email, 0)) error = "That email is already registered. Log in instead.";
        if (error != null) {
            req.setAttribute("error", error);
            req.getRequestDispatcher("/register.jsp").forward(req, res);
            return;
        }
        users.create(name, ic, phone, email, pw);
        res.sendRedirect(req.getContextPath() + "/login.jsp?registered=1");
    }
}
