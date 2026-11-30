package com.alangmanja.view;

import com.alangmanja.data.DataStore;
import com.alangmanja.model.Accommodation;
import com.alangmanja.model.Booking;
import java.awt.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import javax.swing.*;

/** reservation.php - choose dates and guests for the selected accommodation. */
public class ReservationView extends BaseView {

    public ReservationView(Navigator nav) {
        super(nav, "Make a Reservation", "Pick your dates and number of guests");
    }

    @Override
    protected void build() {
        Accommodation acc = Session.selectedAccommodation;
        UI.RoundedPanel card = UI.formCard(520);

        card.add(UI.typeTag(acc.getType()));
        card.add(Box.createVerticalStrut(10));
        JLabel name = UI.label(acc.getName(), Font.BOLD, 22, UI.DARK);
        name.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(name);
        card.add(UI.wrap(acc.getDescription(), 380, UI.MUTED, 14, true));
        JLabel price = UI.label(UI.money(acc.getPrice()) + " per night  |  up to " + acc.getCapacity() + " persons",
                Font.BOLD, 14, UI.GREEN);
        price.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(Box.createVerticalStrut(8));
        card.add(price);
        card.add(Box.createVerticalStrut(22));

        JSpinner in = UI.dateSpinner(LocalDate.now());
        JSpinner out = UI.dateSpinner(LocalDate.now().plusDays(1));
        JSpinner guests = UI.numberSpinner(1, 1, acc.getCapacity());
        card.add(UI.formRow("Check-in date", in));
        card.add(UI.formRow("Check-out date", out));
        card.add(UI.formRow("Number of guests", guests));

        JLabel total = UI.label(" ", Font.BOLD, 18, UI.DARK);
        total.setAlignmentX(Component.CENTER_ALIGNMENT);
        Runnable recalc = () -> {
            long nights = ChronoUnit.DAYS.between(UI.toLocalDate(in), UI.toLocalDate(out));
            if (nights <= 0) {
                total.setText("Check-out must be after check-in");
                total.setForeground(UI.RED);
            } else {
                total.setText("Total: " + UI.money(nights * acc.getPrice()) + "  (" + nights + " night" + (nights > 1 ? "s" : "") + ")");
                total.setForeground(UI.DARK);
            }
        };
        in.addChangeListener(e -> recalc.run());
        out.addChangeListener(e -> recalc.run());
        recalc.run();
        card.add(total);
        card.add(Box.createVerticalStrut(16));

        JButton confirm = UI.primary("Confirm & Proceed to Payment", () -> {
            LocalDate ci = UI.toLocalDate(in);
            LocalDate co = UI.toLocalDate(out);
            long nights = ChronoUnit.DAYS.between(ci, co);
            if (ci.isBefore(LocalDate.now())) {
                UI.error(this, "Check-in date cannot be in the past.");
            } else if (nights <= 0) {
                UI.error(this, "Check-out must be after check-in.");
            } else if (!DataStore.get().isAvailable(acc.getId(), ci, co)) {
                UI.error(this, "Sorry, " + acc.getName() + " is already booked for those dates.");
            } else {
                Booking b = DataStore.get().createBooking(Session.currentUser.getId(), acc.getId(),
                        ci, co, (Integer) guests.getValue(), nights * acc.getPrice());
                Session.selectedBooking = b;
                nav.show(Pages.PAYMENT);
            }
        });
        UI.fullWidth(confirm);
        card.add(confirm);
        card.add(Box.createVerticalStrut(14));
        JLabel back = UI.link("Back to Accommodation", () -> nav.show(Pages.ACCOMMODATION));
        back.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(back);
        setBody(card);
    }
}
