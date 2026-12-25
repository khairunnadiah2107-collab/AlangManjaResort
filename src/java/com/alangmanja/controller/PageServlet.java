package com.alangmanja.controller;

import com.alangmanja.dao.*;
import com.alangmanja.model.Customer;
import com.alangmanja.util.Auth;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/** Read-only pages: home, dashboard, accommodation, promotions, my reservations. */
@WebServlet(urlPatterns = {"/home", "/dashboard", "/accommodation", "/promotions", "/bookings"})
public class PageServlet extends HttpServlet {
    private final AccommodationDA accs = new AccommodationDA();
    private final PromotionDAO promos = new PromotionDAO();
    private final ReservationDA reservations = new ReservationDA();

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
                    Customer c = Auth.customer(req, res);
                    if (c == null) return;
                    req.setAttribute("bookings", reservations.findByCustomer(c.getId()));
                    break;
                default:
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }

        // Some JSP files were renamed, so the file name differs from the URL
        String view = page.equals("accommodation") ? "accommodationForm"
                : page.equals("promotions") ? "promotionsForm"
                : page.equals("bookings") ? "bookingStatusForm"
                : page;
        req.getRequestDispatcher("/" + view + ".jsp").forward(req, res);
    }
}