package com.alangmanja.dao;

import com.alangmanja.model.*;
import com.alangmanja.util.Db;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Time;
import java.util.List;

/** BBQ bookings, lost and found reports, and reviews. */
public class ExtrasDAO {
    public void createBbq(int bookingId, String pkg, Date date, Time time, int pax, double price) throws SQLException {
        Db.update("INSERT INTO bbq_bookings(booking_id,package_type,bbq_date,bbq_time,pax,price) VALUES(?,?,?,?,?,?)", bookingId, pkg, date, time, pax, price);
    }
    public List<BbqBooking> findBbqByUser(int uid) throws SQLException {
        return Db.list("SELECT q.*, b.code FROM bbq_bookings q JOIN bookings b ON b.id=q.booking_id WHERE b.user_id=? ORDER BY q.id DESC", rs -> {
            BbqBooking q = new BbqBooking();
            q.setId(rs.getInt("id")); q.setBookingCode(rs.getString("code")); q.setPackageType(rs.getString("package_type"));
            q.setBbqDate(rs.getDate("bbq_date")); q.setBbqTime(rs.getTime("bbq_time")); q.setPax(rs.getInt("pax")); q.setPrice(rs.getDouble("price"));
            return q;
        }, uid);
    }

    public void createLostFound(int uid, String item, String desc, Date date, String where) throws SQLException {
        Db.update("INSERT INTO lost_found(user_id,item_name,description,date_lost,location) VALUES(?,?,?,?,?)", uid, item, desc, date, where);
    }
    public List<LostFoundItem> findLostFoundByUser(int uid) throws SQLException {
        return Db.list("SELECT * FROM lost_found WHERE user_id=? ORDER BY id DESC", rs -> {
            LostFoundItem i = new LostFoundItem();
            i.setId(rs.getInt("id")); i.setItemName(rs.getString("item_name")); i.setDescription(rs.getString("description"));
            i.setDateLost(rs.getDate("date_lost")); i.setLocation(rs.getString("location")); i.setStatus(rs.getString("status"));
            return i;
        }, uid);
    }

    public Review findReviewByBooking(int bookingId) throws SQLException {
        return Db.one("SELECT * FROM reviews WHERE booking_id=?", rs -> {
            Review r = new Review();
            r.setId(rs.getInt("id")); r.setBookingId(rs.getInt("booking_id")); r.setRating(rs.getInt("rating")); r.setComment(rs.getString("comment"));
            return r;
        }, bookingId);
    }
    public void createReview(int uid, int bookingId, int rating, String comment) throws SQLException {
        Db.update("INSERT INTO reviews(user_id,booking_id,rating,comment) VALUES(?,?,?,?)", uid, bookingId, rating, comment);
    }
}
