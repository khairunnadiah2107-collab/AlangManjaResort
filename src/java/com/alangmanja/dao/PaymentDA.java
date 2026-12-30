package com.alangmanja.dao;

import com.alangmanja.model.Payment;
import com.alangmanja.util.Db;
import java.sql.SQLException;

/** Database access for payments. A payment is stored in the reservation row (table "bookings"). */
public class PaymentDA {
    public Payment findByReservation(int reservationId) throws SQLException {
        return Db.one("SELECT id, code, total, receipt, payment_status FROM bookings WHERE id=?", rs -> {
            Payment p = new Payment();
            p.setReservationId(rs.getInt("id")); p.setReservationCode(rs.getString("code")); p.setAmount(rs.getDouble("total"));
            p.setReceipt(rs.getString("receipt")); p.setStatus(rs.getString("payment_status"));
            return p;
        }, reservationId);
    }

    /** Keeps the uploaded file in the database (a new upload replaces the old one). */
    public void saveReceiptFile(int reservationId, String fileName, byte[] data) throws SQLException {
        Db.run("INSERT INTO receipts(booking_id,file_name,data) VALUES(?,?,?) "
                + "ON CONFLICT (booking_id) DO UPDATE SET file_name=EXCLUDED.file_name, data=EXCLUDED.data", reservationId, fileName, data);
    }

    public byte[] findReceiptFile(int reservationId) throws SQLException {
        return Db.one("SELECT data FROM receipts WHERE booking_id=?", rs -> rs.getBytes(1), reservationId);
    }

    /** Customer uploaded a receipt: the payment waits for staff and the reservation goes under review. */
    public void submitReceipt(int reservationId, String receiptFile) throws SQLException {
        Db.update("UPDATE bookings SET payment_status='pending_verification', status='under_review', receipt=?, receipt_amount=total WHERE id=?", receiptFile, reservationId);
    }
}
