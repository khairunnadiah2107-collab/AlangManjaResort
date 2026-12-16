package com.alangmanja.dao;

import com.alangmanja.model.Reservation;
import com.alangmanja.util.Db;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

/** Database access for reservations (table "bookings"). */
public class ReservationDA {
    private static final String SEL = "SELECT b.*, u.name AS guest_name, a.name AS acc_name FROM bookings b JOIN users u ON u.id=b.user_id JOIN accommodations a ON a.id=b.acc_id ";

    private static Reservation map(java.sql.ResultSet rs) throws SQLException {
        Reservation r = new Reservation();
        r.setId(rs.getInt("id")); r.setCode(rs.getString("code")); r.setCustomerId(rs.getInt("user_id")); r.setAccId(rs.getInt("acc_id"));
        r.setCheckIn(rs.getDate("check_in")); r.setCheckOut(rs.getDate("check_out")); r.setGuests(rs.getInt("guests"));
        r.setTotal(rs.getDouble("total")); r.setStatus(rs.getString("status")); r.setPaymentStatus(rs.getString("payment_status"));
        r.setReceipt(rs.getString("receipt")); r.setGuestName(rs.getString("guest_name")); r.setAccName(rs.getString("acc_name"));
        return r;
    }

    /** True when no active reservation of this accommodation overlaps the dates. */
    public boolean isAvailable(int accId, Date in, Date out) throws SQLException {
        return Db.count("SELECT COUNT(*) FROM bookings WHERE acc_id=? AND status NOT IN ('rejected','cancelled') AND check_in<? AND check_out>?", accId, out, in) == 0;
    }

    /** Saves a reservation as pending/unpaid and gives it a code like BK-2026-007. */
    public Reservation create(int customerId, Reservation r) throws SQLException {
        int id = Db.update("INSERT INTO bookings(code,user_id,acc_id,check_in,check_out,guests,total) VALUES(?,?,?,?,?,?,?)",
                UUID.randomUUID().toString().substring(0, 12), customerId, r.getAccId(), r.getCheckIn(), r.getCheckOut(), r.getGuests(), r.getTotal());
        Db.update("UPDATE bookings SET code=? WHERE id=?", String.format("BK-%d-%03d", java.time.LocalDate.now().getYear(), id), id);
        return findById(id);
    }

    public Reservation findById(int id) throws SQLException { return Db.one(SEL + "WHERE b.id=?", ReservationDA::map, id); }
    public List<Reservation> findByCustomer(int customerId) throws SQLException { return Db.list(SEL + "WHERE b.user_id=? ORDER BY b.id DESC", ReservationDA::map, customerId); }
    public List<Reservation> findAll() throws SQLException { return Db.list(SEL + "ORDER BY b.id DESC", ReservationDA::map); }

    /** Reservations a guest may attach a BBQ to (confirmed or under review). */
    public List<Reservation> findBbqEligible(int customerId) throws SQLException {
        return Db.list(SEL + "WHERE b.user_id=? AND b.status IN ('confirmed','under_review') ORDER BY b.id DESC", ReservationDA::map, customerId);
    }

    public void approve(int id) throws SQLException { Db.update("UPDATE bookings SET status='confirmed', payment_status='paid' WHERE id=? AND status='under_review'", id); }
    public void reject(int id) throws SQLException { Db.update("UPDATE bookings SET status='rejected', payment_status='unpaid' WHERE id=? AND status IN ('under_review','pending')", id); }

    /** Permanently removes a reservation and anything attached to it (reviews, BBQ orders). */
    public void delete(int id) throws SQLException {
        Db.update("DELETE FROM reviews WHERE booking_id=?", id);
        Db.update("DELETE FROM bbq_bookings WHERE booking_id=?", id);
        Db.update("DELETE FROM bookings WHERE id=?", id);
    }
}
