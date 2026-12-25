package com.alangmanja.controller;

import com.alangmanja.dao.AccommodationDAO;
import com.alangmanja.dao.BookingDAO;
import com.alangmanja.model.Accommodation;
import com.alangmanja.model.Booking;
import com.alangmanja.util.Auth;
import com.alangmanja.util.Flash;
import java.io.IOException;
import java.nio.file.*;
import java.sql.Date;
import java.sql.SQLException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/** Use case "Manage reservations": reservation list, edit a reservation, delete a reservation. */
@WebServlet({"/staff/reservations", "/staff/reservations/edit"})
public class StaffReservationServlet extends HttpServlet {
    private final BookingDAO bookings = new BookingDAO();
    private final AccommodationDAO accs = new AccommodationDAO();

    private boolean isEdit(HttpServletRequest req) { return req.getServletPath().endsWith("/edit"); }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (Auth.staff(req, res) == null) return;
        try {
            if (isEdit(req)) {
                Booking b = bookings.findById(Auth.intParam(req, "id"));
                if (b == null || !editable(b)) {
                    Flash.setError(req, "That reservation can no longer be edited.");
                    res.sendRedirect(req.getContextPath() + "/staff/reservations");
                    return;
                }
                showEdit(req, res, b);
            } else {
                req.setAttribute("bookings", bookings.findAll());
                Flash.apply(req);
                req.getRequestDispatcher("/WEB-INF/staff/reservations.jsp").forward(req, res);
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        if (Auth.staff(req, res) == null) return;
        try {
            if (isEdit(req)) save(req, res); else delete(req, res);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    /** Rejected and cancelled reservations are closed, so only open ones can be edited. */
    private boolean editable(Booking b) {
        return "pending".equals(b.getStatus()) || "under_review".equals(b.getStatus()) || "confirmed".equals(b.getStatus());
    }

    private void showEdit(HttpServletRequest req, HttpServletResponse res, Booking b) throws SQLException, ServletException, IOException {
        List<Accommodation> choices = new ArrayList<>();
        for (Accommodation a : accs.findAllForStaff()) if (a.isAvailable() || a.getId() == b.getAccId()) choices.add(a);
        req.setAttribute("b", b);
        req.setAttribute("accs", choices);
        req.getRequestDispatcher("/WEB-INF/staff/reservation-edit.jsp").forward(req, res);
    }

    /** Edit steps: validate, check availability, recalculate the total, save. */
    private void save(HttpServletRequest req, HttpServletResponse res) throws SQLException, ServletException, IOException {
        Booking b = bookings.findById(Auth.intParam(req, "id"));
        if (b == null || !editable(b)) {
            Flash.setError(req, "That reservation can no longer be edited.");
            res.sendRedirect(req.getContextPath() + "/staff/reservations");
            return;
        }
        try {
            Accommodation acc = accs.findById(Auth.intParam(req, "accId"));
            if (acc == null) throw new IllegalArgumentException("Please choose an accommodation.");
            Date in, out;
            try { in = Date.valueOf(Auth.str(req, "checkIn")); out = Date.valueOf(Auth.str(req, "checkOut")); }
            catch (IllegalArgumentException e) { throw new IllegalArgumentException("Please enter valid check-in and check-out dates."); }
            if (!out.after(in)) throw new IllegalArgumentException("Check-out must be after check-in.");
            int guests = Auth.intParam(req, "guests");
            if (guests < 1 || guests > acc.getCapacity())
                throw new IllegalArgumentException("Guests must be between 1 and " + acc.getCapacity() + " for " + acc.getName() + ".");
            if (!bookings.isAvailableExcluding(acc.getId(), in, out, b.getId()))
                throw new IllegalArgumentException(acc.getName() + " is not available for those dates.");
            long nights = ChronoUnit.DAYS.between(in.toLocalDate(), out.toLocalDate());
            double total = nights * acc.getPrice();
            bookings.updateDetails(b.getId(), acc.getId(), in, out, guests, total);
            Flash.set(req, "Reservation " + b.getCode() + " updated. New total: RM " + String.format("%.2f", total) + ".");
            res.sendRedirect(req.getContextPath() + "/staff/reservations");
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            showEdit(req, res, b);
        }
    }

    /** Delete steps: remove the reservation (and its reviews and BBQ orders), then its receipt file. */
    private void delete(HttpServletRequest req, HttpServletResponse res) throws SQLException, IOException {
        Booking b = bookings.findById(Auth.intParam(req, "id"));
        if (b != null) {
            bookings.delete(b.getId());
            deleteReceiptFile(b.getReceipt());
            Flash.set(req, "Reservation " + b.getCode() + " deleted.");
        }
        res.sendRedirect(req.getContextPath() + "/staff/reservations");
    }

    /** Removes the receipt picture from the receipts folder (the folder PaymentServlet saves to). */
    private void deleteReceiptFile(String name) {
        if (name == null || name.isEmpty()) return;
        try {
            Path dir = Paths.get(System.getProperty("user.home"), "AlangManjaReceipts");
            Path f = dir.resolve(name).normalize();
            if (f.startsWith(dir)) Files.deleteIfExists(f);
        } catch (IOException | InvalidPathException e) {
            // the reservation is already deleted; a leftover file is not worth failing the request
        }
    }
}
