package com.alangmanja.model;

/** The payment of one reservation (amount, receipt file and payment status). */
public class Payment {
    private int reservationId;
    private String reservationCode;
    private double amount;
    private String receipt;
    private String status;   // unpaid / pending_verification / paid

    public int getReservationId() { return reservationId; }
    public void setReservationId(int reservationId) { this.reservationId = reservationId; }
    public String getReservationCode() { return reservationCode; }
    public void setReservationCode(String reservationCode) { this.reservationCode = reservationCode; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public String getReceipt() { return receipt; }
    public void setReceipt(String receipt) { this.receipt = receipt; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
