package com.alangmanja.controller;

import com.alangmanja.dao.PromotionDA;
import com.alangmanja.model.Promotion;

import com.alangmanja.dao.AccommodationDA;
import com.alangmanja.dao.CustomerDA;
import com.alangmanja.dao.ReservationDA;
import com.alangmanja.model.*;
import com.alangmanja.model.Accommodation;
import com.alangmanja.util.Auth;
import com.alangmanja.util.Flash;
import java.io.IOException;
import java.nio.file.*;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import com.alangmanja.dao.BBQBookingDA;

/** Make reservation, booking status and manage reservations. */
@WebServlet(urlPatterns = {"/reservation", "/bookings", "/staff/reservations", "/staff/reservations/edit"})
public class ReservationHandler extends HttpServlet {
    private final AccommodationDA accs = new AccommodationDA();
    private final ReservationDA reservations = new ReservationDA();
    private final CustomerDA customers = new CustomerDA();
    private final BBQBookingDA bbqs = new BBQBookingDA();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String path = req.getServletPath();
        if (path.startsWith("/staff")) { manage(req, res); return; }
        if (path.equals("/bookings")) { bookingStatus(req, res); return; }
        startReservation(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String path = req.getServletPath();
        if (path.startsWith("/staff")) { update(req, res); return; }
        book(req, res);
    }

        private void startReservation(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Customer u = Auth.customer(req, res);
        if (u == null) return;
        try { show(req, res, u, Auth.intParam(req, "acc")); } catch (SQLException e) { throw new ServletException(e); }
    }

        private void book(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Customer u = Auth.customer(req, res);
        if (u == null) return;
        HttpSession session = req.getSession();
        int accId = Auth.intParam(req, "accId");
        try {
            if ("confirm".equals(Auth.str(req, "action"))) {
                Reservation r = (Reservation) session.getAttribute("reservation");
                if (r == null) { res.sendRedirect(req.getContextPath() + "/accommodation"); return; }
                Reservation saved = confirmReservation(u.getId(), r);
                session.removeAttribute("reservation");
                res.sendRedirect(req.getContextPath() + "/payment?id=" + saved.getId() + "&new=1");
                return;
            }
            Reservation r = createNewReservation(accId, Auth.str(req, "checkIn"),
                    Auth.str(req, "checkOut").isEmpty() ? Auth.str(req, "lastDay") : Auth.str(req, "checkOut"), Auth.intParam(req, "guests"));
            session.setAttribute("reservation", r);
            req.setAttribute("r", r);
            req.setAttribute("customer", customers.findById(u.getId()));
            req.getRequestDispatcher("/ConfirmReservationForm.jsp").forward(req, res);
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            try { show(req, res, u, accId); } catch (SQLException ex) { throw new ServletException(ex); }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void show(HttpServletRequest req, HttpServletResponse res, Customer u, int accId) throws SQLException, ServletException, IOException {
        Accommodation a = accs.findById(accId);
        if (a == null || !a.isAvailable()) { res.sendRedirect(req.getContextPath() + "/accommodation"); return; }
        req.setAttribute("acc", a);
        req.setAttribute("today", java.time.LocalDate.now().toString());
        req.setAttribute("customer", customers.findById(u.getId()));
        req.getRequestDispatcher("/ReservationForm.jsp").forward(req, res);
    }

    /** Step 1: check the stay details and build the reservation summary (not saved yet). */
    private Reservation createNewReservation(int accId, String in, String out, int guests) throws SQLException {
        Accommodation acc = accs.findById(accId);
        if (acc == null) throw new IllegalArgumentException("Accommodation not found.");
        if (!acc.isAvailable()) throw new IllegalArgumentException("Sorry, " + acc.getName() + " is not available for booking right now.");
        boolean daily = acc.isDaily();
        if (daily && out.isEmpty()) out = in;
        Date checkIn, checkOut;
        try { checkIn = Date.valueOf(in); checkOut = Date.valueOf(out); }
        catch (IllegalArgumentException e) { throw new IllegalArgumentException(daily ? "Please select the date of your visit." : "Please select check-in and check-out dates."); }
        if (checkIn.toLocalDate().isBefore(LocalDate.now())) throw new IllegalArgumentException((daily ? "The visit date" : "Check-in date") + " cannot be in the past.");
        if (daily) {
            if (checkOut.before(checkIn)) throw new IllegalArgumentException("The last day cannot be before the first day.");
            checkOut = Date.valueOf(checkOut.toLocalDate().plusDays(1));
        } else if (!checkOut.after(checkIn)) throw new IllegalArgumentException("Check-out must be after check-in.");
        if (guests < 1 || guests > acc.getCapacity()) throw new IllegalArgumentException("Guests must be between 1 and " + acc.getCapacity() + ".");
        checkAvailable(acc, checkIn, checkOut);

        Reservation r = new Reservation();
        r.setAccId(acc.getId()); r.setAccName(acc.getName()); r.setPricePerNight(acc.getPrice()); r.setPricingType(acc.getPricingType());
        r.setCheckIn(checkIn); r.setCheckOut(checkOut); r.setGuests(guests);
        r.setNights(ChronoUnit.DAYS.between(checkIn.toLocalDate(), checkOut.toLocalDate()));
        r.setAvailability("Confirmed Available");
        // apply the biggest active promotion automatically (one promotion only)
        for (Promotion p : new PromotionDA().findActive())
            if (p.getDiscount() > r.getDiscount()) { r.setDiscount(p.getDiscount()); r.setPromoTitle(p.getTitle()); }
        r.calculateTotal();
        return r;
    }

    /** Step 2: customer pressed "Yes, Confirm". Re-checks availability, then saves the reservation. */
    private Reservation confirmReservation(int customerId, Reservation r) throws SQLException {
        checkAvailable(accs.findById(r.getAccId()), r.getCheckIn(), r.getCheckOut());
        return reservations.create(customerId, r);
    }

    private void checkAvailable(Accommodation acc, Date in, Date out) throws SQLException {
        if (!reservations.isAvailable(acc.getId(), in, out))
            throw new IllegalArgumentException("Sorry, " + acc.getName() + " is already booked for those dates.");
    }

    private void bookingStatus(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Customer c = Auth.customer(req, res);
        if (c == null) return;
        try {
            req.setAttribute("bookings", reservations.findByCustomer(c.getId()));
            req.setAttribute("bbqList", bbqs.findByCustomer(c.getId()));
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        req.getRequestDispatcher("/BookingStatusForm.jsp").forward(req, res);
    }

    private boolean isEdit(HttpServletRequest req) { return req.getServletPath().endsWith("/edit"); }

        private void manage(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (Auth.staff(req, res) == null) return;
        try {
            if (isEdit(req)) {
                Reservation b = reservations.findById(Auth.intParam(req, "id"));
                if (b == null || !editable(b)) {
                    Flash.setError(req, "That reservation can no longer be edited.");
                    res.sendRedirect(req.getContextPath() + "/staff/reservations");
                    return;
                }
                showEdit(req, res, b);
            } else {
                req.setAttribute("bookings", reservations.findAll());
                Flash.apply(req);
                req.getRequestDispatcher("/WEB-INF/staff/reservations.jsp").forward(req, res);
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

        private void update(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        if (Auth.staff(req, res) == null) return;
        try {
            if (isEdit(req)) save(req, res); else delete(req, res);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    /** Rejected and cancelled reservations are closed, so only open ones can be edited. */
    private boolean editable(Reservation b) {
        if ("BBQ only".equals(b.getAccName())) return false;
        return "pending".equals(b.getStatus()) || "under_review".equals(b.getStatus()) || "confirmed".equals(b.getStatus());
    }

    private void showEdit(HttpServletRequest req, HttpServletResponse res, Reservation b) throws SQLException, ServletException, IOException {
        List<Accommodation> choices = new ArrayList<>();
        for (Accommodation a : accs.findAllForStaff()) if (a.isAvailable() || a.getId() == b.getAccId()) choices.add(a);
        req.setAttribute("b", b);
        req.setAttribute("accs", choices);
        req.getRequestDispatcher("/WEB-INF/staff/reservation-edit.jsp").forward(req, res);
    }

    /** Edit steps: validate, check availability, recalculate the total, save. */
    private void save(HttpServletRequest req, HttpServletResponse res) throws SQLException, ServletException, IOException {
        Reservation b = reservations.findById(Auth.intParam(req, "id"));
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
            if (acc.isDaily()) {
                if (out.before(in)) throw new IllegalArgumentException("The last day cannot be before the first day.");
                out = Date.valueOf(out.toLocalDate().plusDays(1));
            } else if (!out.after(in)) throw new IllegalArgumentException("Check-out must be after check-in.");
            int guests = Auth.intParam(req, "guests");
            if (guests < 1 || guests > acc.getCapacity())
                throw new IllegalArgumentException("Guests must be between 1 and " + acc.getCapacity() + " for " + acc.getName() + ".");
            // switched-off accommodations cannot be chosen, but a reservation may stay where it already is
            if (!acc.isAvailable() && acc.getId() != b.getAccId())
                throw new IllegalArgumentException(acc.getName() + " is switched off, so it cannot be booked.");
            if (!reservations.noOverlap(acc.getId(), in, out, b.getId()))
                throw new IllegalArgumentException(acc.getName() + " is already booked for those dates.");
            long nights = ChronoUnit.DAYS.between(in.toLocalDate(), out.toLocalDate());
            double total = nights * acc.getPrice();
            total -= Math.round(total * b.getDiscount()) / 100.0;   // keep the discount given at booking
            reservations.updateDetails(b.getId(), acc.getId(), in, out, guests, total);
            Flash.set(req, "Reservation " + b.getCode() + " updated. New total: RM " + String.format("%.2f", total) + ".");
            res.sendRedirect(req.getContextPath() + "/staff/reservations");
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            showEdit(req, res, b);
        }
    }

    /** Delete steps: remove the reservation (and its reviews and BBQ orders), then its receipt file. */
    private void delete(HttpServletRequest req, HttpServletResponse res) throws SQLException, IOException {
        Reservation b = reservations.findById(Auth.intParam(req, "id"));
        if (b != null) {
            reservations.delete(b.getId());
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
