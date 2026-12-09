package com.alangmanja.controller;

import com.alangmanja.dao.AccommodationDAO;
import com.alangmanja.dao.BookingDAO;
import com.alangmanja.dao.UserDAO;
import com.alangmanja.model.*;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Controller class for the "Make Reservation" use case (same methods as the old
 * ReservationHandler). Invalid input throws IllegalArgumentException with a message
 * that the reservation page shows to the customer.
 */
public class ReservationHandler {
    private final int customerId;
    private final AccommodationDAO accs = new AccommodationDAO();
    private final BookingDAO bookings = new BookingDAO();

    public ReservationHandler(int customerId) { this.customerId = customerId; }

    public User getCustomerDetails() throws SQLException { return new UserDAO().findById(customerId); }

    /** Step 1: check the stay details and build the reservation summary (not saved yet). */
    public Reservation createNewReservation(int accId, String in, String out, int guests) throws SQLException {
        Accommodation acc = accs.findById(accId);
        if (acc == null) throw new IllegalArgumentException("Accommodation not found.");
        Date checkIn, checkOut;
        try { checkIn = Date.valueOf(in); checkOut = Date.valueOf(out); }
        catch (IllegalArgumentException e) { throw new IllegalArgumentException("Please select check-in and check-out dates."); }
        if (checkIn.toLocalDate().isBefore(LocalDate.now())) throw new IllegalArgumentException("Check-in date cannot be in the past.");
        if (!checkOut.after(checkIn)) throw new IllegalArgumentException("Check-out must be after check-in.");
        if (guests < 1 || guests > acc.getCapacity()) throw new IllegalArgumentException("Guests must be between 1 and " + acc.getCapacity() + ".");
        checkAvailable(acc, checkIn, checkOut);

        Reservation r = new Reservation();
        r.setAccId(acc.getId()); r.setAccName(acc.getName()); r.setPricePerNight(acc.getPrice());
        r.setCheckIn(checkIn); r.setCheckOut(checkOut); r.setGuests(guests);
        r.setNights(ChronoUnit.DAYS.between(checkIn.toLocalDate(), checkOut.toLocalDate()));
        r.setAvailability("Confirmed Available");
        r.calculateTotal();
        return r;
    }

    /** Step 2: customer pressed "Yes, Confirm". Re-checks availability, then saves the booking. */
    public Booking confirmReservation(Reservation r) throws SQLException {
        checkAvailable(accs.findById(r.getAccId()), r.getCheckIn(), r.getCheckOut());
        return bookings.create(customerId, r);
    }

    private void checkAvailable(Accommodation acc, Date in, Date out) throws SQLException {
        if (!bookings.isAvailable(acc.getId(), in, out))
            throw new IllegalArgumentException("Sorry, " + acc.getName() + " is already booked for those dates.");
    }
}
