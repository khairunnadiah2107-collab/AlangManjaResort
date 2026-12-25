package com.alangmanja.util;

import com.alangmanja.model.Staff;
import com.alangmanja.model.Customer;
import java.io.IOException;
import javax.servlet.http.*;

/** Session helpers. The logged-in Customer or Staff is kept in the session under the name "user". */
public class Auth {
    private static Object sessionUser(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        return s == null ? null : s.getAttribute("user");
    }

    /** The logged-in customer, or null (no redirect). */
    public static Customer getCustomer(HttpServletRequest req) {
        Object u = sessionUser(req);
        return u instanceof Customer ? (Customer) u : null;
    }

    /** The logged-in staff, or null (no redirect). */
    public static Staff getStaff(HttpServletRequest req) {
        Object u = sessionUser(req);
        return u instanceof Staff ? (Staff) u : null;
    }

    /** The logged-in customer, or null after sending the visitor to the login page. */
    public static Customer customer(HttpServletRequest req, HttpServletResponse res) throws IOException {
        Customer c = getCustomer(req);
        if (c == null) res.sendRedirect(req.getContextPath() + "/authForm.jsp");
        return c;
    }

    /** The logged-in staff, or null after sending the visitor to the login page. */
    public static Staff staff(HttpServletRequest req, HttpServletResponse res) throws IOException {
        Staff a = getStaff(req);
        if (a == null) res.sendRedirect(req.getContextPath() + "/authForm.jsp");
        return a;
    }

    public static int intParam(HttpServletRequest req, String name) {
        try { return Integer.parseInt(req.getParameter(name)); } catch (NumberFormatException e) { return 0; }
    }

    public static String str(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }
}
