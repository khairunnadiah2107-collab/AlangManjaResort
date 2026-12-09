package com.alangmanja.controller;

import com.alangmanja.dao.BookingDAO;
import com.alangmanja.dao.UserDAO;
import com.alangmanja.util.Auth;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/** Admin dashboard: statistics, approve or reject bookings, view receipts. */
@WebServlet("/admin")
public class AdminServlet extends HttpServlet {
    private final BookingDAO bookings = new BookingDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (Auth.admin(req, res) == null) return;
        try {
            req.setAttribute("totalBookings", bookings.countAll());
            req.setAttribute("waiting", bookings.countWaiting());
            req.setAttribute("totalUsers", new UserDAO().count());
            req.setAttribute("revenue", bookings.revenue());
            req.setAttribute("bookings", bookings.findAll());
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        req.getRequestDispatcher("/admin.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (Auth.admin(req, res) == null) return;
        try {
            int id = Auth.intParam(req, "id");
            if ("approve".equals(req.getParameter("decision"))) bookings.approve(id);
            else if ("reject".equals(req.getParameter("decision"))) bookings.reject(id);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        res.sendRedirect(req.getContextPath() + "/admin");
    }
}
