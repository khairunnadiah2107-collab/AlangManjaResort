package com.alangmanja.model;

public class BbqBooking {
    private int id;
    private int bookingId;
    private int pax;
    private String bookingCode;
    private String packageType;
    private java.sql.Date bbqDate;
    private java.sql.Time bbqTime;
    private double price;
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }
    public int getPax() { return pax; }
    public void setPax(int pax) { this.pax = pax; }
    public String getBookingCode() { return bookingCode; }
    public void setBookingCode(String bookingCode) { this.bookingCode = bookingCode; }
    public String getPackageType() { return packageType; }
    public void setPackageType(String packageType) { this.packageType = packageType; }
    public java.sql.Date getBbqDate() { return bbqDate; }
    public void setBbqDate(java.sql.Date bbqDate) { this.bbqDate = bbqDate; }
    public java.sql.Time getBbqTime() { return bbqTime; }
    public void setBbqTime(java.sql.Time bbqTime) { this.bbqTime = bbqTime; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

}
