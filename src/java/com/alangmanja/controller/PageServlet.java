package com.alangmanja.controller;

import com.alangmanja.dao.*;
import com.alangmanja.model.User;
import com.alangmanja.util.Auth;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/** Read-only pages: home, dashboard, accommodation, promotions, my bookings. */
@WebServlet(urlPatterns = {"/home", "/dashboard", "/accommodation", "/promotions", "/bookings"})
public class PageServlet extends HttpServlet {
    private final AccommodationDAO accs = new AccommodationDAO();
    private final PromotionDAO promos = new PromotionDAO();
    private final BookingDAO bookings = new BookingDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String page = req.getServletPath().substring(1);
        try {
            switch (page) {
                case "home":
                    req.setAttribute("accommodations", accs.findAll());
                    req.setAttribute("promotions", promos.findActive());
                    break;
                case "accommodation":
                    req.setAttribute("accommodations", accs.findAll());
                    break;
                case "promotions":
                    req.setAttribute("promotions", promos.findActive());
                    break;
                case "dashboard":
                    if (Auth.customer(req, res) == null) return;
                    break;
                case "bookings":
                    User u = Auth.customer(req, res);
                    if (u == null) return;
                    req.setAttribute("bookings", bookings.findByUser(u.getId()));
                    break;
                default:
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        req.getRequestDispatcher("/" + page + ".jsp").forward(req, res);
    }
}
