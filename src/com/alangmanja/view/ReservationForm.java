package com.alangmanja.view;

import com.alangmanja.controller.ReservationHandler;
import com.alangmanja.data.DataStore;
import com.alangmanja.model.Accommodation;
import com.alangmanja.model.Customer;
import com.alangmanja.model.Reservation;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.MatteBorder;

/**
 * View class for "Make Reservation": Reservation Details screen -> Confirm Your Reservation
 * screen -> "Confirm Reservation?" dialog. Methods follow the diagram:
 * createNewReservation(), confirmReservation(), verifyConfirmReservation().
 */
public class ReservationForm extends BaseView {

    private static final DateTimeFormatter SHOWN = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);

    private ReservationHandler handler;
    private Accommodation acc;
    private Reservation current;

    private CardLayout layout;
    private JPanel stack;
    private JPanel confirmPanel;
    private JSpinner checkIn;
    private JSpinner checkOut;
    private JSpinner guests;

    public ReservationForm(Navigator nav) {
        super(nav, "Make a Reservation", null);
    }

    @Override
    protected JComponent buildTop() {
        return UI.banner("Make a Reservation", "Booking: " + Session.selectedAccommodation.getName());
    }

    @Override
    protected void build() {
        acc = Session.selectedAccommodation;
        handler = new ReservationHandler(Session.currentUser.getId());
        current = null;
        confirmPanel = null;

        layout = new CardLayout();
        stack = new JPanel(layout);
        stack.setOpaque(false);
        stack.add(buildDetailsScreen(handler.getCustomerDetails(Session.currentUser.getId())), "details");
        layout.show(stack, "details");
        setBody(stack);
    }

    // ------------------------------------------------------------ screen 1: Reservation Details
    private JComponent buildDetailsScreen(Customer customer) {
        UI.RoundedPanel card = UI.formCard(520);

        JLabel title = UI.label("Reservation Details", Font.BOLD, 22, UI.DARK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(title);
        JLabel sub = UI.label("Fill in your stay details to check availability.", Font.PLAIN, 13, UI.MUTED);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(Box.createVerticalStrut(4));
        card.add(sub);
        card.add(Box.createVerticalStrut(20));

        card.add(UI.formRow("Customer Name", readOnly(customer.getCustomerName())));
        card.add(UI.formRow("IC Number", readOnly(customer.getIcNumber())));
        card.add(UI.formRow("Phone Number", readOnly(customer.getPhoneNumber())));

        checkIn = UI.dateSpinner(LocalDate.now());
        checkOut = UI.dateSpinner(LocalDate.now().plusDays(1));
        guests = UI.numberSpinner(1, 1, acc.getCapacity());
        card.add(UI.formRow("Check-in Date", checkIn));
        card.add(UI.formRow("Check-out Date", checkOut));
        card.add(UI.formRow("Number of Guests", guests));
        card.add(Box.createVerticalStrut(6));

        JButton next = UI.primary("Check Availability", this::createNewReservation);
        UI.fullWidth(next);
        card.add(next);
        card.add(Box.createVerticalStrut(14));
        JLabel back = UI.link("Back to Accommodation", () -> nav.show(Pages.ACCOMMODATION));
        back.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(back);
        return card;
    }

    private JTextField readOnly(String text) {
        JTextField f = UI.textField();
        f.setText(text);
        f.setEditable(false);
        return f;
    }

    // ------------------------------------------------------------ screen 2: Confirm Your Reservation
    private JComponent buildConfirmScreen(Reservation r) {
        UI.RoundedPanel card = UI.formCard(520);

        JLabel title = UI.label("Confirm Your Reservation", Font.BOLD, 22, UI.DARK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(title);
        JLabel sub = UI.label("Please review the details below before confirming.", Font.PLAIN, 13, UI.MUTED);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(Box.createVerticalStrut(4));
        card.add(sub);
        card.add(Box.createVerticalStrut(18));

        card.add(row("Guest Name", r.getCustomerName(), UI.TEXT));
        card.add(row("Accommodation", r.getAccommodationName(), UI.TEXT));
        card.add(row("Type", capitalize(r.getAccommodationType()), UI.TEXT));
        card.add(row("Check In", r.getCheckInDate().format(SHOWN), UI.TEXT));
        card.add(row("Check Out", r.getCheckOutDate().format(SHOWN), UI.TEXT));
        card.add(row("Guests", String.valueOf(r.getNumberOfGuests()), UI.TEXT));
        card.add(row("Availability", r.getAvailability(), UI.GREEN));
        card.add(row("Subtotal (" + r.getNights() + " night" + (r.getNights() > 1 ? "s" : "") + ")",
                UI.money(r.getSubtotal()), UI.TEXT));
        card.add(row("Total", UI.money(r.getTotal()), UI.DARK));
        card.add(Box.createVerticalStrut(18));

        JButton confirm = UI.primary("Confirm Reservation", this::confirmReservation);
        UI.fullWidth(confirm);
        card.add(confirm);
        card.add(Box.createVerticalStrut(14));
        JLabel change = UI.link("\u2190 Change details", () -> layout.show(stack, "details"));
        change.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(change);
        return card;
    }

    private static String capitalize(String t) {
        return t == null || t.isEmpty() ? t : Character.toUpperCase(t.charAt(0)) + t.substring(1);
    }

    private JPanel row(String label, String value, Color valueColor) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(BorderFactory.createCompoundBorder(new MatteBorder(0, 0, 1, 0, UI.LINE),
                BorderFactory.createEmptyBorder(9, 0, 9, 0)));
        p.add(UI.label(label, Font.PLAIN, 14, UI.MUTED), BorderLayout.WEST);
        p.add(UI.label(value, Font.BOLD, 14, valueColor), BorderLayout.EAST);
        p.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, p.getPreferredSize().height));
        return p;
    }

    // ------------------------------------------------------------ methods named as in the diagram
    /** Reads the stay details, asks the handler to build the reservation, shows the Confirm screen. */
    public void createNewReservation() {
        try {
            current = handler.createNewReservation(acc.getId(), UI.toLocalDate(checkIn),
                    UI.toLocalDate(checkOut), (Integer) guests.getValue());
        } catch (IllegalArgumentException ex) {
            UI.error(this, ex.getMessage());
            return;
        }
        if (confirmPanel != null) {
            stack.remove(confirmPanel);
        }
        confirmPanel = (JPanel) buildConfirmScreen(current);
        stack.add(confirmPanel, "confirm");
        layout.show(stack, "confirm");
        stack.revalidate();
        stack.repaint();
    }

    /** "Confirm Reservation" button pressed: handler re-checks, then the dialog is shown. */
    public void confirmReservation() {
        try {
            current = handler.confirmReservation(current);
        } catch (IllegalArgumentException ex) {
            UI.error(this, ex.getMessage());
            layout.show(stack, "details");
            return;
        }
        verifyConfirmReservation();
    }

    /** Shows the "Confirm Reservation?" dialog and sends the answer to the handler. */
    public void verifyConfirmReservation() {
        Object[] options = {"Yes, Confirm", "Review Again"};
        int choice = JOptionPane.showOptionDialog(this,
                "Please confirm that all reservation details are correct.", "Confirm Reservation?",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        boolean yes = choice == 0;
        try {
            current = handler.verifyConfirmReservation(current, yes);
        } catch (IllegalArgumentException ex) {
            UI.error(this, ex.getMessage());
            layout.show(stack, "details");
            return;
        }
        if (yes) {
            Session.selectedBooking = DataStore.get().findBooking(current.getBookingId());
            nav.show(Pages.PAYMENT);
        } else {
            layout.show(stack, "details");
        }
    }
}
