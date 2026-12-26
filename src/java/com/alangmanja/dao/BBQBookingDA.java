package com.alangmanja.dao;

import com.alangmanja.model.BBQBooking;
import com.alangmanja.util.Db;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Time;
import java.util.List;

/** Database access for BBQ bookings (table "bbq_bookings"). */
public class BBQBookingDA {
    /** BBQ orders of rejected or cancelled reservations do not count. */
    private static final String ACTIVE = "b.status NOT IN ('rejected','cancelled')";

    /** True when another reservation already has the BBQ on this date (only one BBQ per date). */
    public boolean isDateTaken(Date date) throws SQLException {
        return Db.count("SELECT COUNT(*) FROM bbq_bookings q JOIN bookings b ON b.id=q.booking_id WHERE q.bbq_date=? AND " + ACTIVE, date) > 0;
    }

    /** The upcoming BBQ dates that are taken, as JSON for the date picker, for example ["2027-01-10","2027-01-15"]. */
    public String takenDatesJson() throws SQLException {
        List<String> parts = Db.list("SELECT DISTINCT q.bbq_date FROM bbq_bookings q JOIN bookings b ON b.id=q.booking_id WHERE q.bbq_date>=CURRENT_DATE AND " + ACTIVE + " ORDER BY q.bbq_date",
                rs -> "\"" + rs.getDate(1) + "\"");
        return "[" + String.join(",", parts) + "]";
    }

    /**
     * Saves the BBQ order and adds its price to the reservation total.
     * If the reservation was already fully paid, the BBQ price becomes a balance the customer still has to pay.
     * Returns the new reservation total.
     */
    public double createAndAddToTotal(int reservationId, String pkg, Date date, Time time, int pax, double price) throws SQLException {
        Db.update("INSERT INTO bbq_bookings(booking_id,package_type,bbq_date,bbq_time,pax,price) VALUES(?,?,?,?,?,?)", reservationId, pkg, date, time, pax, price);
        Db.update("UPDATE bookings SET total=total+?, payment_status=CASE WHEN payment_status='paid' THEN 'unpaid' ELSE payment_status END WHERE id=?", price, reservationId);
        return Db.sum("SELECT total FROM bookings WHERE id=?", reservationId);
    }

    public List<BBQBooking> findByCustomer(int customerId) throws SQLException {
        return Db.list("SELECT q.*, b.code FROM bbq_bookings q JOIN bookings b ON b.id=q.booking_id WHERE b.user_id=? ORDER BY q.id DESC", rs -> {
            BBQBooking q = new BBQBooking();
            q.setId(rs.getInt("id")); q.setBookingCode(rs.getString("code")); q.setPackageType(rs.getString("package_type"));
            q.setBbqDate(rs.getDate("bbq_date")); q.setBbqTime(rs.getTime("bbq_time")); q.setPax(rs.getInt("pax")); q.setPrice(rs.getDouble("price"));
            return q;
        }, customerId);
    }
}
