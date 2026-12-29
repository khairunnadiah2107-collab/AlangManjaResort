package com.alangmanja.dao;
import java.util.*;
import java.sql.Date;

import com.alangmanja.model.Report;
import com.alangmanja.util.Db;
import java.sql.SQLException;

/** Database access for the staff dashboard summary. */
public class ReportDA {
    public Report generateSummary() throws SQLException {
        Report r = new Report();
        r.setTotalReservations(Db.count("SELECT COUNT(*) FROM bookings"));
        r.setWaitingReservations(Db.count("SELECT COUNT(*) FROM bookings WHERE status IN ('pending','under_review')"));
        r.setTotalCustomers(Db.count("SELECT COUNT(*) FROM users WHERE UPPER(role)='CUSTOMER'"));
        r.setRevenue(Db.sum("SELECT SUM(paid_amount) FROM bookings"));
        return r;
    }

    public Map<String, Object> summary(Date from, Date to) throws SQLException {
        String w = " WHERE check_in>=? AND check_in<?";
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("total", Db.count("SELECT COUNT(*) FROM bookings" + w, from, to));
        m.put("confirmed", Db.count("SELECT COUNT(*) FROM bookings" + w + " AND status='confirmed'", from, to));
        m.put("waiting", Db.count("SELECT COUNT(*) FROM bookings" + w + " AND status IN ('pending','under_review')", from, to));
        m.put("closed", Db.count("SELECT COUNT(*) FROM bookings" + w + " AND status IN ('rejected','cancelled')", from, to));
        m.put("revenue", Db.sum("SELECT SUM(paid_amount) FROM bookings" + w, from, to));
        m.put("bbqCount", Db.count("SELECT COUNT(*) FROM bbq_bookings WHERE bbq_date>=? AND bbq_date<?", from, to));
        m.put("bbqRevenue", Db.sum("SELECT SUM(price) FROM bbq_bookings WHERE bbq_date>=? AND bbq_date<?", from, to));
        return m;
    }

    /** Reservations and money received (paid_amount) per accommodation. */
    public List<Map<String, Object>> byAccommodation(Date from, Date to) throws SQLException {
        return Db.list("SELECT a.name AS name, COUNT(b.id) AS cnt, SUM(b.paid_amount) AS rev "
                + "FROM bookings b JOIN accommodations a ON a.id=b.acc_id WHERE b.check_in>=? AND b.check_in<? GROUP BY a.name ORDER BY a.name", rs -> {
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("name", rs.getString("name")); r.put("count", rs.getInt("cnt")); r.put("revenue", rs.getDouble("rev"));
            return r;
        }, from, to);
    }
}
