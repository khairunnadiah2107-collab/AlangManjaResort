package com.alangmanja.model;

public class Reservation {
    private int accId;
    private int guests;
    private long nights;
    private String accName;
    private String availability;
    private java.sql.Date checkIn;
    private java.sql.Date checkOut;
    private double pricePerNight;
    private double subtotal;
    private double total;
    public int getAccId() { return accId; }
    public void setAccId(int accId) { this.accId = accId; }
    public int getGuests() { return guests; }
    public void setGuests(int guests) { this.guests = guests; }
    public long getNights() { return nights; }
    public void setNights(long nights) { this.nights = nights; }
    public String getAccName() { return accName; }
    public void setAccName(String accName) { this.accName = accName; }
    public String getAvailability() { return availability; }
    public void setAvailability(String availability) { this.availability = availability; }
    public java.sql.Date getCheckIn() { return checkIn; }
    public void setCheckIn(java.sql.Date checkIn) { this.checkIn = checkIn; }
    public java.sql.Date getCheckOut() { return checkOut; }
    public void setCheckOut(java.sql.Date checkOut) { this.checkOut = checkOut; }
    public double getPricePerNight() { return pricePerNight; }
    public void setPricePerNight(double pricePerNight) { this.pricePerNight = pricePerNight; }
    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }
    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }
    public void calculateTotal() { subtotal = nights * pricePerNight; total = subtotal; }
}
