package com.alangmanja.model;

import java.time.LocalDate;
import java.time.LocalTime;

/** Model class (maps to a table in database/schema.sql). */
public class BbqBooking {

    private int id;
    private int bookingId;
    private String packageType;
    private LocalDate bbqDate;
    private LocalTime bbqTime;
    private int numPax;
    private double price;

    public BbqBooking() {
    }

    public BbqBooking(int id, int bookingId, String packageType, LocalDate bbqDate, LocalTime bbqTime, int numPax, double price) {
        this.id = id;
        this.bookingId = bookingId;
        this.packageType = packageType;
        this.bbqDate = bbqDate;
        this.bbqTime = bbqTime;
        this.numPax = numPax;
        this.price = price;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public String getPackageType() {
        return packageType;
    }

    public void setPackageType(String packageType) {
        this.packageType = packageType;
    }

    public LocalDate getBbqDate() {
        return bbqDate;
    }

    public void setBbqDate(LocalDate bbqDate) {
        this.bbqDate = bbqDate;
    }

    public LocalTime getBbqTime() {
        return bbqTime;
    }

    public void setBbqTime(LocalTime bbqTime) {
        this.bbqTime = bbqTime;
    }

    public int getNumPax() {
        return numPax;
    }

    public void setNumPax(int numPax) {
        this.numPax = numPax;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }
}
