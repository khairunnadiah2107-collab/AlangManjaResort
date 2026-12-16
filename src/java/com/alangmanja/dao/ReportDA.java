package com.alangmanja.dao;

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
        r.setRevenue(Db.sum("SELECT SUM(total) FROM bookings WHERE payment_status='paid'"));
        return r;
    }
}