package com.alangmanja.dao;

import com.alangmanja.model.Review;
import com.alangmanja.util.Db;
import java.sql.SQLException;

/** Database access for reviews (table "reviews"). */
public class ReviewDA {
    public Review findByReservation(int reservationId) throws SQLException {
        return Db.one("SELECT * FROM reviews WHERE booking_id=?", rs -> {
            Review r = new Review();
            r.setId(rs.getInt("id")); r.setBookingId(rs.getInt("booking_id")); r.setRating(rs.getInt("rating")); r.setComment(rs.getString("comment"));
            return r;
        }, reservationId);
    }

    public void create(int customerId, int reservationId, int rating, String comment) throws SQLException {
        Db.update("INSERT INTO reviews(user_id,booking_id,rating,comment) VALUES(?,?,?,?)", customerId, reservationId, rating, comment);
    }
}
