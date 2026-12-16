package com.alangmanja.dao;

import com.alangmanja.model.BbqBooking;
import com.alangmanja.util.Db;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Time;
import java.util.List;

/** Database access for BBQ bookings (table "bbq_bookings"). */
public class BBQBookingDA {
    public void create(int reservationId, String pkg, Date date, Time time, int pax, double price) throws SQLException {
        Db.update("INSERT INTO bbq_bookings(booking_id,package_type,bbq_date,bbq_time,pax,price) VALUES(?,?,?,?,?,?)", reservationId, pkg, date, time, pax, price);
    }

    public List<BbqBooking> findByCustomer(int customerId) throws SQLException {
        return Db.list("SELECT q.*, b.code FROM bbq_bookings q JOIN bookings b ON b.id=q.booking_id WHERE b.user_id=? ORDER BY q.id DESC", rs -> {
            BbqBooking q = new BbqBooking();
            q.setId(rs.getInt("id")); q.setBookingCode(rs.getString("code")); q.setPackageType(rs.getString("package_type"));
            q.setBbqDate(rs.getDate("bbq_date")); q.setBbqTime(rs.getTime("bbq_time")); q.setPax(rs.getInt("pax")); q.setPrice(rs.getDouble("price"));
            return q;
        }, customerId);
    }
}
