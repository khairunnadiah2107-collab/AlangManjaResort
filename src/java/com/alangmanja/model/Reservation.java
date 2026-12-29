package com.alangmanja.model;

/**
 * One reservation. It is first built as a summary (not saved yet), then saved
 * in the "bookings" table when the customer confirms.
 * (Merges the old Booking and Reservation classes.)
 */
public class Reservation {
    private int id;
    private int customerId;
    private int accId;
    private int guests;
    private long nights;
    private String code;
    private String guestName;
    private String accName;
    private String status;
    private String paymentStatus;
    private String receipt;
    private String availability;
    private java.sql.Date checkIn;
    private java.sql.Date checkOut;
    private double pricePerNight;
    private double subtotal;
    private double total;
    private double paidAmount;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }
    public int getAccId() { return accId; }
    public void setAccId(int accId) { this.accId = accId; }
    public int getGuests() { return guests; }
    public void setGuests(int guests) { this.guests = guests; }
    public long getNights() { return nights; }
    public void setNights(long nights) { this.nights = nights; }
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
    public double getPaidAmount() { return paidAmount; }
    public void setPaidAmount(double paidAmount) { this.paidAmount = paidAmount; }
    /** What the customer still has to pay (the booking total minus what staff have verified as paid). */
    public double getBalance() { return Math.max(0, total - paidAmount); }
    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    private int discount;          // percent taken off the stay (from an active promotion)
    private String promoTitle;
    public int getDiscount() { return discount; }
    public void setDiscount(int discount) { this.discount = discount; }
    public String getPromoTitle() { return promoTitle; }
    public void setPromoTitle(String promoTitle) { this.promoTitle = promoTitle; }
    public double getDiscountAmount() { return Math.round(subtotal * discount) / 100.0; }

    private String pricingType;
    public String getPricingType() { return pricingType; }
    public void setPricingType(String pricingType) { this.pricingType = pricingType; }
    public boolean isDaily() { return "DAILY".equals(pricingType); }
    /** Day use is stored with check_out = the day after the last day; this is the date to show. */
    public java.sql.Date getLastDay() {
        if (checkOut == null || !isDaily()) return checkOut;
        return java.sql.Date.valueOf(checkOut.toLocalDate().minusDays(1));
    }

    public void calculateTotal() { subtotal = nights * pricePerNight; total = subtotal - getDiscountAmount(); }
    public boolean isClosed() { return "rejected".equals(status) || "cancelled".equals(status); }
}
