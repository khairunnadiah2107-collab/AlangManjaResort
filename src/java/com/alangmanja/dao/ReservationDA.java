package com.alangmanja.dao;
import com.alangmanja.model.*;

import com.alangmanja.model.Reservation;
import com.alangmanja.util.Db;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

/** Database access for reservations (table "bookings"). */
public class ReservationDA {
    private static final String SEL = "SELECT b.*, u.name AS guest_name, a.name AS acc_name, a.pricing_type AS pricing_type FROM bookings b JOIN users u ON u.id=b.user_id JOIN accommodations a ON a.id=b.acc_id ";

    private static Reservation map(java.sql.ResultSet rs) throws SQLException {
        Reservation r = new Reservation();
        r.setId(rs.getInt("id")); r.setCode(rs.getString("code")); r.setCustomerId(rs.getInt("user_id")); r.setAccId(rs.getInt("acc_id"));
        r.setCheckIn(rs.getDate("check_in")); r.setCheckOut(rs.getDate("check_out")); r.setGuests(rs.getInt("guests"));
        r.setTotal(rs.getDouble("total")); r.setStatus(rs.getString("status")); r.setPaymentStatus(rs.getString("payment_status"));
        r.setReceipt(rs.getString("receipt")); r.setGuestName(rs.getString("guest_name")); r.setAccName(rs.getString("acc_name"));
        r.setPaidAmount(rs.getDouble("paid_amount"));
        r.setDiscount(rs.getInt("discount"));
        r.setPricingType(rs.getString("pricing_type"));
        return r;
    }

    /** True when the accommodation is switched on and no active reservation of it overlaps the dates. */
    public boolean isAvailable(int accId, Date in, Date out) throws SQLException {
        if (Db.count("SELECT COUNT(*) FROM accommodations WHERE id=? AND available=TRUE", accId) == 0) return false;
        return Db.count("SELECT COUNT(*) FROM bookings WHERE acc_id=? AND status NOT IN ('rejected','cancelled') AND check_in<? AND check_out>?", accId, out, in) == 0;
    }

    /**
     * The nights that are already taken for one accommodation, as JSON for the date picker,
     * for example [{"in":"2027-01-10","out":"2027-01-12"}]. "out" is the check-out day (that night is free).
     */
    public String occupiedRangesJson(int accId) throws SQLException {
        List<String> parts = Db.list("SELECT check_in, check_out FROM bookings WHERE acc_id=? AND status NOT IN ('rejected','cancelled') AND check_out>CURRENT_DATE ORDER BY check_in",
                rs -> "{\"in\":\"" + rs.getDate(1) + "\",\"out\":\"" + rs.getDate(2) + "\"}", accId);
        return "[" + String.join(",", parts) + "]";
    }

    /** Saves a reservation as pending/unpaid and gives it a code like BK-2026-007. */
    public Reservation create(int customerId, Reservation r) throws SQLException {
        int id = Db.update("INSERT INTO bookings(code,user_id,acc_id,check_in,check_out,guests,total,discount) VALUES(?,?,?,?,?,?,?,?)",
                UUID.randomUUID().toString().substring(0, 12), customerId, r.getAccId(), r.getCheckIn(), r.getCheckOut(), r.getGuests(), r.getTotal(), r.getDiscount());
        Db.update("UPDATE bookings SET code=? WHERE id=?", String.format("BK-%d-%03d", java.time.LocalDate.now().getYear(), id), id);
        return findById(id);
    }

    /** A BBQ without a stay is saved as a booking under a hidden "BBQ only" item, so payment works the same way. */
    public Reservation createBbqOnly(int customerId, Date date, int pax) throws SQLException {
        if (Db.count("SELECT COUNT(*) FROM accommodations WHERE type='BBQ'") == 0)
            Db.update("INSERT INTO accommodations(type,name,description,price,capacity,available) VALUES('BBQ','BBQ only','BBQ without a stay',0,12,FALSE)");
        Reservation r = new Reservation();
        r.setAccId(Db.count("SELECT MIN(id) FROM accommodations WHERE type='BBQ'"));
        r.setCheckIn(date); r.setCheckOut(date); r.setGuests(pax);
        return create(customerId, r);
    }

    public Reservation findById(int id) throws SQLException { return Db.one(SEL + "WHERE b.id=?", ReservationDA::map, id); }
    public List<Reservation> findByCustomer(int customerId) throws SQLException { return Db.list(SEL + "WHERE b.user_id=? ORDER BY b.id DESC", ReservationDA::map, customerId); }
    public List<Reservation> findAll() throws SQLException { return Db.list(SEL + "ORDER BY b.id DESC", ReservationDA::map); }

    /**
     * Reservations a guest may attach a BBQ to: unpaid ones (pending) and confirmed ones.
     * A reservation whose payment is being checked by staff is left out, because its total must not change meanwhile.
     */
    public List<Reservation> findBbqEligible(int customerId) throws SQLException {
        return Db.list(SEL + "WHERE b.user_id=? AND b.status IN ('pending','confirmed') AND b.payment_status<>'pending_verification' ORDER BY b.id DESC", ReservationDA::map, customerId);
    }

    public int countUnderReview() throws SQLException { return Db.count("SELECT COUNT(*) FROM bookings WHERE status='under_review'"); }

    /** Staff approve a payment: everything on the total is now paid. */
    public int approve(int id) throws SQLException { return Db.update("UPDATE bookings SET status='confirmed', payment_status='paid', paid_amount=total WHERE id=? AND status='under_review'", id); }
    /** Staff reject a payment. A reservation that was never paid is rejected; one that was already paid (extra BBQ money) stays confirmed with the balance still due. */
    public int reject(int id) throws SQLException {
        return Db.update("UPDATE bookings SET status=CASE WHEN paid_amount>0 THEN 'confirmed' ELSE 'rejected' END, payment_status='unpaid' WHERE id=? AND status IN ('under_review','pending')", id);
    }

    /** Permanently removes a reservation and anything attached to it (reviews, BBQ orders). */
    public void delete(int id) throws SQLException {
        Db.update("DELETE FROM reviews WHERE booking_id=?", id);
        Db.update("DELETE FROM bbq_bookings WHERE booking_id=?", id);
        Db.update("DELETE FROM bookings WHERE id=?", id);
    }

    /** True when no other active booking of this accommodation overlaps the dates (ignores the on/off switch). */
    public boolean noOverlap(int accId, Date in, Date out, int ignoreBookingId) throws SQLException {
        return Db.count("SELECT COUNT(*) FROM bookings WHERE id<>? AND acc_id=? AND status NOT IN ('rejected','cancelled') AND check_in<? AND check_out>?", ignoreBookingId, accId, out, in) == 0;
    }

    /** Staff edit: new accommodation, dates, guests and recalculated total. */
    public void updateDetails(int id, int accId, Date in, Date out, int guests, double total) throws SQLException {
        Db.update("UPDATE bookings SET acc_id=?, check_in=?, check_out=?, guests=?, total=?+COALESCE((SELECT SUM(price) FROM bbq_bookings WHERE booking_id=?),0) WHERE id=?", accId, in, out, guests, total, id, id);
        // a reservation that was already paid but now costs more has a balance to pay again
        Db.update("UPDATE bookings SET payment_status='unpaid' WHERE id=? AND payment_status='paid' AND total>paid_amount", id);
    }

    /** Reservations whose check-in date falls in [from, to) (used by the reports). */
    public List<Reservation> findByCheckInBetween(Date from, Date to) throws SQLException {
        return Db.list(SEL + "WHERE b.check_in>=? AND b.check_in<? ORDER BY b.check_in, b.id", ReservationDA::map, from, to);
    }
}
