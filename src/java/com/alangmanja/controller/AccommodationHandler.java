package com.alangmanja.controller;

import com.alangmanja.dao.*;
import com.alangmanja.model.Accommodation;
import com.alangmanja.model.Customer;
import com.alangmanja.util.Auth;
import com.alangmanja.util.Flash;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/** View and manage accommodations (also the home page). */
@WebServlet(urlPatterns = {"/home", "/accommodation", "/staff/accommodations", "/staff/accommodations/edit"})
public class AccommodationHandler extends HttpServlet {
    private final AccommodationDA accs = new AccommodationDA();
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
        boolean home = req.getServletPath().equals("/home");
        try {
            req.setAttribute("accommodations", accs.findAll());
            if (home) req.setAttribute("promotions", promos.findActive());
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        req.getRequestDispatcher(home ? "/home.jsp" : "/AccommodationForm.jsp").forward(req, res);
    }

    private boolean isEdit(HttpServletRequest req) { return req.getServletPath().endsWith("/edit"); }

        private void manage(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (Auth.staff(req, res) == null) return;
        try {
            if (isEdit(req)) {
                int id = Auth.intParam(req, "id");
                Accommodation a = id == 0 ? null : accs.findById(id);
                if (id != 0 && a == null) { res.sendRedirect(req.getContextPath() + "/staff/accommodations"); return; }
                req.setAttribute("a", a);
                req.getRequestDispatcher("/WEB-INF/staff/accommodation-form.jsp").forward(req, res);
            } else {
                req.setAttribute("accommodations", accs.findAllForStaff());
                Flash.apply(req);
                req.getRequestDispatcher("/WEB-INF/staff/accommodations.jsp").forward(req, res);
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
            Accommodation a = accs.findById(Auth.intParam(req, "id"));
            if (a != null) {
                boolean on = "on".equals(Auth.str(req, "state"));
                accs.setAvailable(a.getId(), on);
                Flash.set(req, a.getName() + " is now " + (on ? "available for booking." : "unavailable. Customers can no longer book it."));
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        res.sendRedirect(req.getContextPath() + "/staff/accommodations");
    }

    private void save(HttpServletRequest req, HttpServletResponse res) throws SQLException, ServletException, IOException {
        int id = Auth.intParam(req, "id");
        try {
            String type = Auth.str(req, "type"), name = Auth.str(req, "name"), desc = Auth.str(req, "description");
            String facilities = Auth.str(req, "facilities"), pricingType = Auth.str(req, "pricingType"), image = Auth.str(req, "image");
            if (type.isEmpty() || type.length() > 50) throw new IllegalArgumentException("Please enter the type (for example Chalet, Campsite or Gazebo).");
            if (name.isEmpty() || name.length() > 100) throw new IllegalArgumentException("Please enter a name (up to 100 characters).");
            if (desc.length() > 255) throw new IllegalArgumentException("The description can be at most 255 characters.");
            if (facilities.length() > 255) throw new IllegalArgumentException("The facilities list can be at most 255 characters.");
            if (!pricingType.equals("NIGHTLY") && !pricingType.equals("DAILY")) throw new IllegalArgumentException("Please choose per night or per day.");
            if (image.length() > 255 || !image.matches("[A-Za-z0-9._-]*")) throw new IllegalArgumentException("Enter only the image file name, for example gazebo.jpg.");
            double price;
            try { price = Double.parseDouble(Auth.str(req, "price")); } catch (NumberFormatException e) { price = -1; }
            if (price <= 0) throw new IllegalArgumentException("The price must be more than 0.");
            int capacity = Auth.intParam(req, "capacity");
            if (capacity < 1) throw new IllegalArgumentException("Capacity must be at least 1 guest.");
            int minCapacity = Auth.str(req, "minCapacity").isEmpty() ? 1 : Auth.intParam(req, "minCapacity");
            if (minCapacity < 1 || minCapacity > capacity) throw new IllegalArgumentException("Minimum guests must be between 1 and the maximum.");

            Accommodation a = new Accommodation();
            a.setId(id); a.setType(type); a.setName(name); a.setDescription(desc); a.setPrice(price); a.setCapacity(capacity);
            a.setMinCapacity(minCapacity); a.setPricingType(pricingType);
            a.setFacilities(facilities.isEmpty() ? null : facilities); a.setImage(image.isEmpty() ? null : image);
            a.setAvailable("on".equals(Auth.str(req, "available")));
            if (id == 0) accs.create(a); else accs.update(a);
            Flash.set(req, name + (id == 0 ? " added." : " updated."));
            res.sendRedirect(req.getContextPath() + "/staff/accommodations");
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("a", id == 0 ? null : accs.findById(id));
            req.getRequestDispatcher("/WEB-INF/staff/accommodation-form.jsp").forward(req, res);
        }
    }
}
