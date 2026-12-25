package com.alangmanja.controller;

import com.alangmanja.dao.BookingDAO;
import com.alangmanja.dao.UserDAO;
import com.alangmanja.util.Auth;
import com.alangmanja.util.Flash;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/**
 * Staff dashboard: resort statistics and one card for each staff use case.
 * (The class keeps its old name and the /admin address; the people who use it are called staff.)
 */
@WebServlet("/admin")
public class AdminServlet extends HttpServlet {
    private final BookingDAO bookings = new BookingDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (Auth.staff(req, res) == null) return;
        try {
            req.setAttribute("totalBookings", bookings.countAll());
            req.setAttribute("waiting", bookings.countWaiting());
            req.setAttribute("toVerify", bookings.countToVerify());
            req.setAttribute("totalUsers", new UserDAO().count());
            req.setAttribute("revenue", bookings.revenue());
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        Flash.apply(req);
        req.getRequestDispatcher("/admin.jsp").forward(req, res);
    }
}
