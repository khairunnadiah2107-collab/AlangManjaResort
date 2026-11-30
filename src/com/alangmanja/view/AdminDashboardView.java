package com.alangmanja.view;

import com.alangmanja.data.DataStore;
import com.alangmanja.model.Booking;
import java.awt.*;
import java.io.File;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** admin_dashboard.php - statistics + approve / reject bookings (staff only). */
public class AdminDashboardView extends BaseView {

    public AdminDashboardView(Navigator nav) {
        super(nav, "Admin Dashboard", "Manage Alang Manja Resort operations");
    }

    @Override
    protected void build() {
        DataStore db = DataStore.get();
        JPanel col = new JPanel();
        col.setOpaque(false);
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));

        JPanel stats = new JPanel(new GridLayout(1, 4, 20, 0));
        stats.setOpaque(false);
        stats.add(stat(String.valueOf(db.countBookings(null)), "Total Bookings", UI.DARK));
        stats.add(stat(String.valueOf(db.countBookings("under_review") + db.countBookings("pending")), "Pending / Under Review", new Color(0x856404)));
        stats.add(stat(String.valueOf(db.countUsers()), "Registered Users", UI.DARK));
        stats.add(stat(UI.money(db.totalRevenue()), "Total Revenue", UI.GREEN));
        stats.setAlignmentX(Component.LEFT_ALIGNMENT);
        col.add(stats);
        col.add(Box.createVerticalStrut(28));

        JLabel t = UI.label("Manage Bookings", Font.BOLD, 20, UI.DARK);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        col.add(t);
        col.add(Box.createVerticalStrut(10));

        List<Booking> all = db.getAllBookings();
        String[] cols = {"Code", "Guest", "Accommodation", "Check In", "Check Out", "Total", "Status", "Payment"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        for (Booking b : all) {
            model.addRow(new Object[]{b.getBookingCode(), db.findUserById(b.getUserId()).getName(),
                db.findAccommodation(b.getAccommodationId()).getName(), b.getCheckIn().format(DMY),
                b.getCheckOut().format(DMY), UI.money(b.getTotalPrice()),
                b.getStatus().replace('_', ' '), b.getPaymentStatus().replace('_', ' ')});
        }
        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(UI.font(Font.PLAIN, 13));
        table.setSelectionBackground(new Color(0xd4edda));
        table.setSelectionForeground(UI.TEXT);
        table.getTableHeader().setFont(UI.font(Font.BOLD, 13));
        table.getTableHeader().setReorderingAllowed(false);
        JScrollPane sp = new JScrollPane(table);
        sp.setPreferredSize(new Dimension(900, 260));
        sp.setAlignmentX(Component.LEFT_ALIGNMENT);
        col.add(sp);
        col.add(Box.createVerticalStrut(12));

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btns.setOpaque(false);
        btns.add(UI.small("Approve", UI.GREEN, () -> act(table, all, true)));
        btns.add(UI.small("Reject", UI.RED, () -> act(table, all, false)));
        btns.add(UI.small("View Receipt", UI.TAN, () -> {
            Booking b = selected(table, all);
            if (b == null) {
                return;
            }
            if (b.getPaymentReceipt() == null) {
                UI.info(this, "This booking has no receipt yet.");
                return;
            }
            try {
                Desktop.getDesktop().open(new File(b.getPaymentReceipt()));
            } catch (Exception ex) {
                UI.error(this, "Cannot open receipt: " + ex.getMessage());
            }
        }));
        btns.setAlignmentX(Component.LEFT_ALIGNMENT);
        col.add(btns);

        // TODO (team): Manage Accommodation, Manage Users and Reports screens (placeholders in the PHP version too)
        setBody(col, true, 60);
    }

    private Booking selected(JTable table, List<Booking> all) {
        int row = table.getSelectedRow();
        if (row < 0) {
            UI.error(this, "Please select a booking in the table first.");
            return null;
        }
        return all.get(table.convertRowIndexToModel(row));
    }

    private void act(JTable table, List<Booking> all, boolean approve) {
        Booking b = selected(table, all);
        if (b == null) {
            return;
        }
        if (approve) {
            DataStore.get().approveBooking(b.getId());
        } else {
            DataStore.get().rejectBooking(b.getId());
        }
        onShow();
    }

    private JComponent stat(String value, String label, Color color) {
        UI.RoundedPanel c = UI.card(20);
        JLabel v = UI.label(value, Font.BOLD, 28, color);
        v.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel l = UI.label(label, Font.PLAIN, 14, UI.MUTED);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        c.add(v);
        c.add(l);
        return c;
    }
}
