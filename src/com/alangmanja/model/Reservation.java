package com.alangmanja.model;

import com.alangmanja.data.DataStore;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Domain class: one reservation being made. It holds what the Confirm screen shows and
 * knows how to calculate its total and confirm (save) itself.
 * Status: "Pending" -> "Awaiting Confirmation" -> "Confirmed".
 */
public class Reservation {

    private final int customerId;
    private final String customerName;
    private final int accommodationId;
    private final String accommodationName;
    private final String accommodationType;
    private final double pricePerNight;
    private final LocalDate checkInDate;
    private final LocalDate checkOutDate;
    private final int numberOfGuests;

    private long nights;
    private double subtotal;
    private double total;
    private String availability = "Not checked";
    private String status = "Pending";
    private int bookingId;
    private String bookingCode;

    private Reservation(Customer customer, Accommodation acc, LocalDate checkIn, LocalDate checkOut, int guests) {
        this.customerId = customer.getCustomerId();
        this.customerName = customer.getCustomerName();
        this.accommodationId = acc.getId();
        this.accommodationName = acc.getName();
        this.accommodationType = acc.getType();
        this.pricePerNight = acc.getPrice();
        this.checkInDate = checkIn;
        this.checkOutDate = checkOut;
        this.numberOfGuests = guests;
    }

    /** Creates a new reservation for the customer (nothing is saved yet). */
    public static Reservation createReservation(Customer customer, Accommodation acc,
            LocalDate checkIn, LocalDate checkOut, int guests) {
        return new Reservation(customer, acc, checkIn, checkOut, guests);
    }

    /** Works out the number of nights, the subtotal and the total. */
    public void calculateTotal() {
        nights = ChronoUnit.DAYS.between(checkInDate, checkOutDate);
        subtotal = nights * pricePerNight;
        total = subtotal;
    }

    /** Saves the reservation (as a booking) and marks it Confirmed. */
    public void confirmReservation() {
        Booking b = DataStore.get().createBooking(customerId, accommodationId,
                checkInDate, checkOutDate, numberOfGuests, total);
        bookingId = b.getId();
        bookingCode = b.getBookingCode();
        status = "Confirmed";
    }

    public int getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public int getAccommodationId() { return accommodationId; }
    public String getAccommodationName() { return accommodationName; }
    public String getAccommodationType() { return accommodationType; }
    public LocalDate getCheckInDate() { return checkInDate; }
    public LocalDate getCheckOutDate() { return checkOutDate; }
    public int getNumberOfGuests() { return numberOfGuests; }
    public long getNights() { return nights; }
    public double getSubtotal() { return subtotal; }
    public double getTotal() { return total; }
    public String getAvailability() { return availability; }
    public void setAvailability(String availability) { this.availability = availability; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getBookingId() { return bookingId; }
    public String getBookingCode() { return bookingCode; }
}
