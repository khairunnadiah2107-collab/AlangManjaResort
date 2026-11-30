package com.alangmanja.view;

import com.alangmanja.data.DataStore;
import com.alangmanja.model.Booking;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;

/** bbq_booking.php */
public class BbqBookingView extends BaseView {

    private static final String[] PKG_KEY = {"standard", "premium", "deluxe"};
    private static final String[] PKG_LABEL = {"Standard - RM30 (4 pax)", "Premium - RM50 (8 pax)", "Deluxe - RM80 (12 pax)"};
    private static final double[] PKG_PRICE = {30, 50, 80};

    public BbqBookingView(Navigator nav) {
        super(nav, "BBQ Booking", "Add BBQ to your stay at Alang Manja Resort");
    }

    @Override
    protected void build() {
        List<Booking> eligible = DataStore.get().getBbqEligibleBookings(Session.currentUser.getId());
        UI.RoundedPanel card = UI.formCard(500);

        JComboBox<String> bookingBox = UI.combo();
        for (Booking b : eligible) {
            bookingBox.addItem(b.getBookingCode() + " - "
                    + DataStore.get().findAccommodation(b.getAccommodationId()).getName());
        }
        JComboBox<String> pkgBox = UI.combo();
        for (String s : PKG_LABEL) {
            pkgBox.addItem(s);
        }
        JSpinner date = UI.dateSpinner(LocalDate.now());
        JSpinner time = UI.timeSpinner();
        JSpinner pax = UI.numberSpinner(2, 1, 12);

        if (eligible.isEmpty()) {
            UI.RoundedPanel warn = UI.card(14);
            warn.setBackground(new Color(0xfff3cd));
            warn.add(UI.wrap("You need a confirmed booking to add BBQ.", 400, new Color(0x856404), 14, false));
            warn.add(UI.link("Book now", () -> nav.show(Pages.ACCOMMODATION)));
            UI.fullWidth(warn);
            card.add(warn);
            card.add(Box.createVerticalStrut(16));
        } else {
            card.add(UI.formRow("Your booking", bookingBox));
        }
        card.add(UI.formRow("BBQ package", pkgBox));
        card.add(UI.formRow("Date", date));
        card.add(UI.formRow("Time", time));
        card.add(UI.formRow("Number of people", pax));

        UI.RoundedPanel inc = UI.card(14);
        inc.setBackground(new Color(0xf8f9fa));
        inc.add(UI.label("BBQ Package Includes:", Font.BOLD, 13, UI.TEXT));
        inc.add(UI.wrap("\u2022 BBQ grill and charcoal", 400, UI.MUTED, 13, false));
        inc.add(UI.wrap("\u2022 Basic cooking utensils", 400, UI.MUTED, 13, false));
        inc.add(UI.wrap("\u2022 Picnic table and chairs", 400, UI.MUTED, 13, false));
        UI.fullWidth(inc);
        card.add(inc);
        card.add(Box.createVerticalStrut(16));

        JButton submit = UI.primary("Book BBQ", () -> {
            LocalDate d = UI.toLocalDate(date);
            int idx = pkgBox.getSelectedIndex();
            if (d.isBefore(LocalDate.now())) {
                UI.error(this, "BBQ date cannot be in the past.");
                return;
            }
            Booking chosen = eligible.get(bookingBox.getSelectedIndex());
            DataStore.get().createBbqBooking(chosen.getId(), PKG_KEY[idx], d,
                    UI.toLocalTime(time), (Integer) pax.getValue(), PKG_PRICE[idx]);
            UI.info(this, "BBQ booked successfully!");
            nav.show(Pages.DASHBOARD);
        });
        submit.setEnabled(!eligible.isEmpty());
        UI.fullWidth(submit);
        card.add(submit);
        card.add(Box.createVerticalStrut(14));
        JLabel back = UI.link("Back to Activities", () -> nav.show(Pages.ACTIVITIES));
        back.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(back);
        setBody(card);
    }
}
