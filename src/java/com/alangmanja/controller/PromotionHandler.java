package com.alangmanja.controller;

import com.alangmanja.model.Promotion;
import com.alangmanja.util.Auth;
import com.alangmanja.util.Flash;
import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import com.alangmanja.dao.PromotionDA;

/** View and manage promotions. */
@WebServlet(urlPatterns = {"/promotions", "/staff/promotions", "/staff/promotions/edit"})
public class PromotionHandler extends HttpServlet {
    private final PromotionDA promos = new PromotionDA();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String path = req.getServletPath();
        if (path.startsWith("/staff")) { manage(req, res); return; }
        view(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String path = req.getServletPath();
        update(req, res);
    }

    private void view(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            req.setAttribute("promotions", promos.findActive());
        } catch (SQLException e) {
            log("Could not retrieve promotions", e);
            req.setAttribute("error", "Sorry, promotions cannot be loaded right now. Please try again later.");
        }
        req.getRequestDispatcher("/PromotionsForm.jsp").forward(req, res);
    }

    private boolean isEdit(HttpServletRequest req) { return req.getServletPath().endsWith("/edit"); }

        private void manage(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (Auth.staff(req, res) == null) return;
        try {
            if (isEdit(req)) {
                int id = Auth.intParam(req, "id");
                Promotion p = id == 0 ? null : promos.findById(id);
                if (id != 0 && p == null) { res.sendRedirect(req.getContextPath() + "/staff/promotions"); return; }
                req.setAttribute("p", p);
                req.getRequestDispatcher("/WEB-INF/staff/promotion-form.jsp").forward(req, res);
            } else {
                req.setAttribute("promotions", promos.findAll());
                Flash.apply(req);
                req.getRequestDispatcher("/WEB-INF/staff/ManagePromotionsForm.jsp").forward(req, res);
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

        private void update(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        if (Auth.staff(req, res) == null) return;
        try {
            if (isEdit(req)) { save(req, res); return; }
            Promotion p = promos.findById(Auth.intParam(req, "id"));
            String action = Auth.str(req, "action");
            if (p != null && "delete".equals(action)) {
                promos.delete(p.getId());
                Flash.set(req, "Promotion \"" + p.getTitle() + "\" deleted.");
            } else if (p != null && ("on".equals(action) || "off".equals(action))) {
                promos.setActive(p.getId(), "on".equals(action));
                Flash.set(req, "Promotion \"" + p.getTitle() + "\" is now " + ("on".equals(action) ? "active." : "switched off."));
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        res.sendRedirect(req.getContextPath() + "/staff/promotions");
    }

    private void save(HttpServletRequest req, HttpServletResponse res) throws SQLException, ServletException, IOException {
        int id = Auth.intParam(req, "id");
        try {
            String title = Auth.str(req, "title"), desc = Auth.str(req, "description");
            if (title.isEmpty() || title.length() > 100) throw new IllegalArgumentException("Please enter a title (up to 100 characters).");
            if (desc.length() > 255) throw new IllegalArgumentException("The description can be at most 255 characters.");
            int discount = Auth.intParam(req, "discount");
            if (discount < 1 || discount > 100) throw new IllegalArgumentException("The discount must be between 1 and 100 percent.");
            Date until = null;
            if (!Auth.str(req, "validUntil").isEmpty()) {
                try { until = Date.valueOf(Auth.str(req, "validUntil")); }
                catch (IllegalArgumentException e) { throw new IllegalArgumentException("Please enter a valid \"valid until\" date."); }
            }
            boolean active = "on".equals(Auth.str(req, "active"));
            if (id == 0) promos.create(title, desc, discount, until, active);
            else promos.update(id, title, desc, discount, until, active);
            Flash.set(req, "Promotion \"" + title + "\"" + (id == 0 ? " added." : " updated."));
            res.sendRedirect(req.getContextPath() + "/staff/promotions");
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("p", id == 0 ? null : promos.findById(id));
            req.getRequestDispatcher("/WEB-INF/staff/promotion-form.jsp").forward(req, res);
        }
    }
}
