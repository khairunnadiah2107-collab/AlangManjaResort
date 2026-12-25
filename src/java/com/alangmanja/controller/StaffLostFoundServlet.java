package com.alangmanja.controller;

import com.alangmanja.dao.ExtrasDAO;
import com.alangmanja.util.Auth;
import com.alangmanja.util.Flash;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/** Use case "Manage lost and found reports": see every report and update its status. */
@WebServlet("/staff/lostfound")
public class StaffLostFoundServlet extends HttpServlet {
    private final ExtrasDAO extras = new ExtrasDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (Auth.staff(req, res) == null) return;
        try {
            req.setAttribute("reports", extras.findAllLostFound());
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        Flash.apply(req);
        req.getRequestDispatcher("/WEB-INF/staff/lostfound.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (Auth.staff(req, res) == null) return;
        String status = Auth.str(req, "status");
        try {
            if (status.matches("pending|found|returned|closed")) {
                if (extras.updateLostFoundStatus(Auth.intParam(req, "id"), status) == 0) Flash.setError(req, "Report not found.");
                else Flash.set(req, "Report status changed to " + status + ".");
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        res.sendRedirect(req.getContextPath() + "/staff/lostfound");
    }
}
