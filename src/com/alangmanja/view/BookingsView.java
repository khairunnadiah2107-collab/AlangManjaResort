package com.alangmanja.view;

import com.alangmanja.data.DataStore;
import com.alangmanja.model.Booking;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** booking_status.php - the guest's own bookings. */
public class BookingsView extends BaseView {

    public BookingsView(Navigator nav) {
        super(nav, "My Bookings", "Track your reservation status");
    }

    @Override
    protected void build() {
        List<Booking> list = DataStore.get().getBookingsByUser(Session.currentUser.getId());

        if (list.isEmpty()) {
            UI.RoundedPanel empty = UI.formCard(460);
            JLabel h = UI.label("No Bookings Yet", Font.BOLD, 22, UI.DARK);
            h.setAlignmentX(Component.CENTER_ALIGNMENT);
            empty.add(h);
            empty.add(Box.createVerticalStrut(8));
            empty.add(UI.wrap("Start your adventure by making a reservation!", 380, UI.MUTED, 14, true));
            empty.add(Box.createVerticalStrut(18));
            JButton b = UI.accent("Book Now", () -> nav.show(Pages.ACCOMMODATION));
            b.setAlignmentX(Component.CENTER_ALIGNMENT);
            empty.add(b);
            setBody(empty);
            return;
        }

        JPanel col = new JPanel();
        col.setOpaque(false);
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.add(row(true, new String[]{"Booking ID", "Accommodation", "Check In", "Check Out", "Total", "Status", "Payment", "Action"}, null));
        col.add(Box.createVerticalStrut(8));
        for (Booking b : list) {
            col.add(row(false, null, b));
            col.add(Box.createVerticalStrut(8));
        }
        setBody(col, true, 40);
    }

    private JComponent row(boolean header, String[] heads, Booking b) {
        UI.RoundedPanel r = new UI.RoundedPanel(header ? 12 : 14);
        r.setBackground(header ? UI.GREEN : Color.WHITE);
        r.setLayout(new GridLayout(1, 8, 8, 0));
        r.setBorder(new EmptyBorder(12, 16, 14, 20));
        r.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        r.setPreferredSize(new Dimension(900, 58));

        if (header) {
            for (String h : heads) {
                r.add(UI.label(h, Font.BOLD, 13, Color.WHITE));
            }
            return r;
        }

        String acc = DataStore.get().findAccommodation(b.getAccommodationId()).getName();
        r.add(UI.label(b.getBookingCode(), Font.BOLD, 13, UI.TEXT));
        r.add(UI.label(acc, Font.PLAIN, 13, UI.TEXT));
        r.add(UI.label(b.getCheckIn().format(DMY), Font.PLAIN, 13, UI.TEXT));
        r.add(UI.label(b.getCheckOut().format(DMY), Font.PLAIN, 13, UI.TEXT));
        r.add(UI.label(UI.money(b.getTotalPrice()), Font.PLAIN, 13, UI.TEXT));
        r.add(left(UI.statusPill(b.getStatus())));

        JLabel pay;
        switch (b.getPaymentStatus()) {
            case "paid":
                pay = UI.label("Paid", Font.BOLD, 13, new Color(0x155724));
                break;
            case "pending_verification":
                pay = UI.label("Pending", Font.BOLD, 13, new Color(0x856404));
                break;
            default:
                pay = UI.label("Unpaid", Font.BOLD, 13, new Color(0x721c24));
        }
        r.add(pay);

        boolean closed = b.getStatus().equals("rejected") || b.getStatus().equals("cancelled");
        if (b.getPaymentStatus().equals("unpaid") && !closed) {
            r.add(left(UI.small("Pay Now", UI.TAN, () -> {
                Session.selectedBooking = b;
                nav.show(Pages.PAYMENT);
            })));
        } else if (b.getStatus().equals("confirmed") && b.getPaymentStatus().equals("paid")) {
            r.add(left(UI.small("Review", UI.GREEN, () -> {
                Session.selectedBooking = b;
                nav.show(Pages.REVIEW);
            })));
        } else {
            r.add(UI.label("-", Font.PLAIN, 13, UI.MUTED));
        }
        return r;
    }

    private JPanel left(JComponent c) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.setOpaque(false);
        p.add(c);
        return p;
    }
}
