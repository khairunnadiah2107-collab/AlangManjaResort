package com.alangmanja.util;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/** One-time message shown after a redirect (for example "Reservation updated."). */
public class Flash {
    public static void set(HttpServletRequest req, String message) {
        req.getSession().setAttribute("flash", message);
    }

    /** A one-time problem message (shown in red). */
    public static void setError(HttpServletRequest req, String message) {
        req.getSession().setAttribute("flashError", message);
    }

    /** Moves a waiting message into the request so the page header shows it once. */
    public static void apply(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s == null) return;
        Object m = s.getAttribute("flash");
        if (m != null) { req.setAttribute("done", m); s.removeAttribute("flash"); }
        Object e = s.getAttribute("flashError");
        if (e != null) { req.setAttribute("error", e); s.removeAttribute("flashError"); }
    }
}
