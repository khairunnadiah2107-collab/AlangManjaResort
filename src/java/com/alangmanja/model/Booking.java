package com.alangmanja.model;

public class Booking {
    private int id;
    private int userId;
    private int accId;
    private int guests;
    private String code;
    private String guestName;
    private String accName;
    private String status;
    private String paymentStatus;
    private String receipt;
    private java.sql.Date checkIn;
    private java.sql.Date checkOut;
    private double total;
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public int getAccId() { return accId; }
    public void setAccId(int accId) { this.accId = accId; }
    public int getGuests() { return guests; }
    public void setGuests(int guests) { this.guests = guests; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getGuestName() { return guestName; }
    public void setGuestName(String guestName) { this.guestName = guestName; }
    public String getAccName() { return accName; }
    public void setAccName(String accName) { this.accName = accName; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    public String getReceipt() { return receipt; }
    public void setReceipt(String receipt) { this.receipt = receipt; }
    public java.sql.Date getCheckIn() { return checkIn; }
    public void setCheckIn(java.sql.Date checkIn) { this.checkIn = checkIn; }
    public java.sql.Date getCheckOut() { return checkOut; }
    public void setCheckOut(java.sql.Date checkOut) { this.checkOut = checkOut; }
    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }
    public boolean isClosed() { return "rejected".equals(status) || "cancelled".equals(status); }
}
