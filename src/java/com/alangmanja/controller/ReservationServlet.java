package com.alangmanja.controller;

import com.alangmanja.dao.AccommodationDA;
import com.alangmanja.model.*;
import com.alangmanja.util.Auth;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/** View flow: Reservation Details -> Confirm Your Reservation -> payment. */
@WebServlet("/reservation")
public class ReservationServlet extends HttpServlet {
    private final AccommodationDA accs = new AccommodationDA();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Customer u = Auth.customer(req, res);
        if (u == null) return;
        try { show(req, res, u, Auth.intParam(req, "acc")); } catch (SQLException e) { throw new ServletException(e); }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Customer u = Auth.customer(req, res);
        if (u == null) return;
        ReservationHandler handler = new ReservationHandler(u.getId());
        HttpSession session = req.getSession();
        int accId = Auth.intParam(req, "accId");
        try {
            if ("confirm".equals(Auth.str(req, "action"))) {
                Reservation r = (Reservation) session.getAttribute("reservation");
                if (r == null) { res.sendRedirect(req.getContextPath() + "/accommodation"); return; }
                Reservation saved = handler.confirmReservation(r);
                session.removeAttribute("reservation");
                res.sendRedirect(req.getContextPath() + "/payment?id=" + saved.getId() + "&new=1");
                return;
            }
            Reservation r = handler.createNewReservation(accId, Auth.str(req, "checkIn"), Auth.str(req, "checkOut"), Auth.intParam(req, "guests"));
            session.setAttribute("reservation", r);
            req.setAttribute("r", r);
            req.setAttribute("customer", handler.getCustomerDetails());
            req.getRequestDispatcher("/reservationForm.jsp").forward(req, res);
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            try { show(req, res, u, accId); } catch (SQLException ex) { throw new ServletException(ex); }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void show(HttpServletRequest req, HttpServletResponse res, Customer u, int accId) throws SQLException, ServletException, IOException {
        Accommodation a = accs.findById(accId);
        if (a == null) { res.sendRedirect(req.getContextPath() + "/accommodation"); return; }
        req.setAttribute("acc", a);
        req.setAttribute("customer", new ReservationHandler(u.getId()).getCustomerDetails());
        req.getRequestDispatcher("/reservationForm.jsp").forward(req, res);
    }
}
