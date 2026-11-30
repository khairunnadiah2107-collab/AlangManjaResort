package com.alangmanja.view;

import com.alangmanja.model.Accommodation;
import com.alangmanja.model.Booking;
import com.alangmanja.model.User;

/** Replaces PHP $_SESSION: remembers who is logged in and what was selected. */
public final class Session {

    public static User currentUser;
    public static Accommodation selectedAccommodation; // set by Accommodation -> Reservation
    public static Booking selectedBooking;             // set by Reservation/Bookings -> Payment/Review

    private Session() {
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static boolean isAdmin() {
        return currentUser != null && "admin".equals(currentUser.getRole());
    }

    public static void logout() {
        currentUser = null;
        selectedAccommodation = null;
        selectedBooking = null;
    }
}
