package com.alangmanja.view;

import com.alangmanja.data.DataStore;
import com.alangmanja.model.Booking;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

/** payment.php - upload a bank-transfer receipt. */
public class PaymentView extends BaseView {

    private File receipt;

    public PaymentView(Navigator nav) {
        super(nav, "Payment", "Upload your bank transfer receipt to secure your booking");
    }

    @Override
    protected void build() {
        receipt = null;
        Booking b = Session.selectedBooking;
        String accName = DataStore.get().findAccommodation(b.getAccommodationId()).getName();

        UI.RoundedPanel card = UI.formCard(540);
        JLabel code = UI.label("Booking " + b.getBookingCode(), Font.BOLD, 22, UI.DARK);
        code.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(code);
        card.add(Box.createVerticalStrut(14));

        card.add(summary("Accommodation", accName));
        card.add(summary("Check-in", b.getCheckIn().format(DMY)));
        card.add(summary("Check-out", b.getCheckOut().format(DMY)));
        card.add(summary("Guests", String.valueOf(b.getNumGuests())));
        card.add(summary("Total to pay", UI.money(b.getTotalPrice())));
        card.add(Box.createVerticalStrut(16));

        if (!b.getPaymentStatus().equals("unpaid")) {
            card.add(UI.wrap("Payment already submitted. Status: " + b.getPaymentStatus().replace('_', ' ')
                    + ". Please wait for the resort to verify your receipt.", 440, UI.GREEN, 14, true));
            card.add(Box.createVerticalStrut(16));
            JButton go = UI.primary("Go to My Bookings", () -> nav.show(Pages.BOOKINGS));
            UI.fullWidth(go);
            card.add(go);
            setBody(card);
            return;
        }

        UI.RoundedPanel info = UI.card(14);
        info.setBackground(new Color(0xf8f9fa));
        info.add(UI.wrap("Please transfer the total amount to:", 370, UI.TEXT, 13, false));
        // TODO (team): replace with the resort's real bank details
        info.add(UI.wrap("Bank: [BANK NAME]   |   Account: [ACCOUNT NO.]   |   Name: Alang Manja Resort", 370, UI.MUTED, 13, false));
        info.add(UI.wrap("Use your booking code as the payment reference.", 370, UI.MUTED, 13, false));
        UI.fullWidth(info);
        card.add(info);
        card.add(Box.createVerticalStrut(16));

        JLabel fileName = UI.label("No file selected", Font.PLAIN, 13, UI.MUTED);
        JButton choose = UI.small("Choose Receipt...", UI.GREEN, () -> {
            JFileChooser fc = new JFileChooser();
            fc.setFileFilter(new FileNameExtensionFilter("Receipt (jpg, png, pdf)", "jpg", "jpeg", "png", "pdf"));
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                receipt = fc.getSelectedFile();
                fileName.setText(receipt.getName());
            }
        });
        JPanel pick = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        pick.setOpaque(false);
        pick.add(choose);
        pick.add(fileName);
        card.add(UI.formRow("Payment receipt", pick));

        JButton submit = UI.primary("Submit Payment", () -> {
            if (receipt == null) {
                UI.error(this, "Please select your receipt file first.");
                return;
            }
            try {
                Path dir = java.nio.file.Paths.get("uploads", "receipts");
                Files.createDirectories(dir);
                String ext = receipt.getName().contains(".")
                        ? receipt.getName().substring(receipt.getName().lastIndexOf('.')) : ".jpg";
                Path target = dir.resolve("receipt_" + b.getBookingCode() + "_" + System.currentTimeMillis() + ext);
                Files.copy(receipt.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
                DataStore.get().submitPayment(b.getId(), target.toString());
                UI.info(this, "Payment submitted! Your booking is under review.");
                nav.show(Pages.BOOKINGS);
            } catch (Exception ex) {
                UI.error(this, "Failed to upload receipt. Please try again.\n" + ex.getMessage());
            }
        });
        UI.fullWidth(submit);
        card.add(submit);
        card.add(Box.createVerticalStrut(14));
        JLabel later = UI.link("Pay later (go to My Bookings)", () -> nav.show(Pages.BOOKINGS));
        later.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(later);
        setBody(card);
    }

    private JPanel summary(String k, String v) {
        JPanel r = new JPanel(new BorderLayout());
        r.setOpaque(false);
        r.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UI.LINE));
        r.add(UI.label(k, Font.PLAIN, 14, UI.MUTED), BorderLayout.WEST);
        r.add(UI.label(v, Font.BOLD, 14, UI.TEXT), BorderLayout.EAST);
        r.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        r.setAlignmentX(Component.CENTER_ALIGNMENT);
        return r;
    }
}
