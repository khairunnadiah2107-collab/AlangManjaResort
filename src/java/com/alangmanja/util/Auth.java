package com.alangmanja.util;

import com.alangmanja.model.User;
import java.io.IOException;
import javax.servlet.http.*;

public class Auth {
    public static User user(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        return s == null ? null : (User) s.getAttribute("user");
    }

    /** The logged-in customer, or null after sending the visitor to the login page. */
    public static User customer(HttpServletRequest req, HttpServletResponse res) throws IOException {
        User u = user(req);
        if (u == null || u.isAdmin()) { res.sendRedirect(req.getContextPath() + "/login.jsp"); return null; }
        return u;
    }

    /** The logged-in admin, or null after sending the visitor to the login page. */
    public static User admin(HttpServletRequest req, HttpServletResponse res) throws IOException {
        User u = user(req);
        if (u == null || !u.isAdmin()) { res.sendRedirect(req.getContextPath() + "/login.jsp"); return null; }
        return u;
    }

    public static int intParam(HttpServletRequest req, String name) {
        try { return Integer.parseInt(req.getParameter(name)); } catch (NumberFormatException e) { return 0; }
    }

    public static String str(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }
}
