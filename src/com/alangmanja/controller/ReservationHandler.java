package com.alangmanja.controller;

import com.alangmanja.data.DataStore;
import com.alangmanja.model.Accommodation;
import com.alangmanja.model.Customer;
import com.alangmanja.model.Reservation;
import java.time.LocalDate;

/**
 * Controller class for the "Make Reservation" use case.
 * The form (view) calls these methods; this class calls the domain classes
 * (Customer, Reservation). Invalid input throws IllegalArgumentException with a
 * message that the form shows to the user.
 */
public class ReservationHandler {

    private final int customerId;

    public ReservationHandler(int customerId) {
        this.customerId = customerId;
    }

    /** Asks the Customer class for the customer's name, IC number and phone number. */
    public Customer getCustomerDetails(int customerId) {
        return Customer.getCustomerDetails(customerId);
    }

    /** Step 1: check the stay details and build the reservation summary (not saved yet). */
    public Reservation createNewReservation(int accId, LocalDate checkIn, LocalDate checkOut, int guests) {
        Customer customer = getCustomerDetails(customerId);
        Accommodation acc = DataStore.get().findAccommodation(accId);
        if (acc == null) {
            throw new IllegalArgumentException("Accommodation not found.");
        }
        if (checkIn == null || checkOut == null) {
            throw new IllegalArgumentException("Please select check-in and check-out dates.");
        }
        if (checkIn.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Check-in date cannot be in the past.");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new IllegalArgumentException("Check-out must be after check-in.");
        }
        if (guests < 1 || guests > acc.getCapacity()) {
            throw new IllegalArgumentException("Guests must be between 1 and " + acc.getCapacity() + ".");
        }
        checkAvailable(acc, checkIn, checkOut);

        Reservation reservation = Reservation.createReservation(customer, acc, checkIn, checkOut, guests);
        reservation.setAvailability("Confirmed Available");
        reservation.calculateTotal();
        return reservation;
    }

    /** Step 2: customer pressed "Confirm Reservation". Re-checks availability, waits for verification. */
    public Reservation confirmReservation(Reservation reservation) {
        recheck(reservation);
        reservation.setStatus("Awaiting Confirmation");
        return reservation;
    }

    /** Step 3: answer of the "Confirm Reservation?" dialog (Yes, Confirm / Review Again). */
    public Reservation verifyConfirmReservation(Reservation reservation, boolean confirmed) {
        if (confirmed) {
            recheck(reservation);
            reservation.confirmReservation();
        } else {
            reservation.setStatus("Pending");
        }
        return reservation;
    }

    private void recheck(Reservation r) {
        checkAvailable(DataStore.get().findAccommodation(r.getAccommodationId()), r.getCheckInDate(), r.getCheckOutDate());
    }

    private void checkAvailable(Accommodation acc, LocalDate in, LocalDate out) {
        if (!DataStore.get().isAvailable(acc.getId(), in, out)) {
            throw new IllegalArgumentException("Sorry, " + acc.getName() + " is already booked for those dates.");
        }
    }
}
