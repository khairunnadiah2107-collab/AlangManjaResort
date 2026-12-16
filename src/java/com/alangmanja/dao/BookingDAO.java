package com.alangmanja.dao;

import com.alangmanja.model.*;
import com.alangmanja.util.Db;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public class BookingDAO {
    private static final String SEL = "SELECT b.*, u.name AS guest_name, a.name AS acc_name FROM bookings b JOIN users u ON u.id=b.user_id JOIN accommodations a ON a.id=b.acc_id ";

    private static Booking map(java.sql.ResultSet rs) throws SQLException {
        Booking b = new Booking();
        b.setId(rs.getInt("id")); b.setCode(rs.getString("code")); b.setUserId(rs.getInt("user_id")); b.setAccId(rs.getInt("acc_id"));
        b.setCheckIn(rs.getDate("check_in")); b.setCheckOut(rs.getDate("check_out")); b.setGuests(rs.getInt("guests"));
        b.setTotal(rs.getDouble("total")); b.setStatus(rs.getString("status")); b.setPaymentStatus(rs.getString("payment_status"));
        b.setReceipt(rs.getString("receipt")); b.setGuestName(rs.getString("guest_name")); b.setAccName(rs.getString("acc_name"));
        return b;
    }

    /** True when no active booking of this accommodation overlaps the dates. */
    public boolean isAvailable(int accId, Date in, Date out) throws SQLException {
        return isAvailableExcluding(accId, in, out, 0);
    }

    /** Same check, ignoring one booking (used when staff edit that booking). */
    public boolean isAvailableExcluding(int accId, Date in, Date out, int ignoreBookingId) throws SQLException {
        AccommodationDAO.ensureSchema();
        if (Db.count("SELECT COUNT(*) FROM accommodations WHERE id=? AND available=TRUE", accId) == 0) return false;
        return Db.count("SELECT COUNT(*) FROM bookings WHERE id<>? AND acc_id=? AND status NOT IN ('rejected','cancelled') AND check_in<? AND check_out>?", ignoreBookingId, accId, out, in) == 0;
    }

    /** Saves a booking as pending/unpaid and gives it a code like BK-2026-007. */
    public Booking create(int userId, Reservation r) throws SQLException {
        int id = Db.update("INSERT INTO bookings(code,user_id,acc_id,check_in,check_out,guests,total) VALUES(?,?,?,?,?,?,?)",
                UUID.randomUUID().toString().substring(0, 12), userId, r.getAccId(), r.getCheckIn(), r.getCheckOut(), r.getGuests(), r.getTotal());
        Db.update("UPDATE bookings SET code=? WHERE id=?", String.format("BK-%d-%03d", java.time.LocalDate.now().getYear(), id), id);
        return findById(id);
    }

    public Booking findById(int id) throws SQLException { return Db.one(SEL + "WHERE b.id=?", BookingDAO::map, id); }
    public List<Booking> findByUser(int uid) throws SQLException { return Db.list(SEL + "WHERE b.user_id=? ORDER BY b.id DESC", BookingDAO::map, uid); }
    public List<Booking> findAll() throws SQLException { return Db.list(SEL + "ORDER BY b.id DESC", BookingDAO::map); }

    /** Bookings a guest may attach a BBQ to (confirmed or under review). */
    public List<Booking> findBbqEligible(int uid) throws SQLException {
        return Db.list(SEL + "WHERE b.user_id=? AND b.status IN ('confirmed','under_review') ORDER BY b.id DESC", BookingDAO::map, uid);
    }

    public void submitPayment(int id, String receiptPath) throws SQLException {
        Db.update("UPDATE bookings SET payment_status='pending_verification', status='under_review', receipt=? WHERE id=?", receiptPath, id);
    }
    public int approve(int id) throws SQLException { return Db.update("UPDATE bookings SET status='confirmed', payment_status='paid' WHERE id=? AND status='under_review'", id); }
    public int reject(int id) throws SQLException { return Db.update("UPDATE bookings SET status='rejected', payment_status='unpaid' WHERE id=? AND status IN ('under_review','pending')", id); }

    /** Staff edit: new accommodation, dates, guests and recalculated total. */
    public void updateDetails(int id, int accId, Date in, Date out, int guests, double total) throws SQLException {
        Db.update("UPDATE bookings SET acc_id=?, check_in=?, check_out=?, guests=?, total=? WHERE id=?", accId, in, out, guests, total, id);
    }

    /** Reservations whose check-in date falls in [from, to) (used by the reports). */
    public List<Booking> findByCheckInBetween(Date from, Date to) throws SQLException {
        return Db.list(SEL + "WHERE b.check_in>=? AND b.check_in<? ORDER BY b.check_in, b.id", BookingDAO::map, from, to);
    }

    /** Permanently removes a booking and anything attached to it (reviews, BBQ orders). */
    public void delete(int id) throws SQLException {
        Db.update("DELETE FROM reviews WHERE booking_id=?", id);
        Db.update("DELETE FROM bbq_bookings WHERE booking_id=?", id);
        Db.update("DELETE FROM bookings WHERE id=?", id);
    }

    public int countAll() throws SQLException { return Db.count("SELECT COUNT(*) FROM bookings"); }
    public int countWaiting() throws SQLException { return Db.count("SELECT COUNT(*) FROM bookings WHERE status IN ('pending','under_review')"); }
    public int countToVerify() throws SQLException { return Db.count("SELECT COUNT(*) FROM bookings WHERE status='under_review'"); }
    public double revenue() throws SQLException { return Db.sum("SELECT SUM(total) FROM bookings WHERE payment_status='paid'"); }
}
