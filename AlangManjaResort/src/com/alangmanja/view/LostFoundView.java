package com.alangmanja.view;

import com.alangmanja.data.DataStore;
import com.alangmanja.model.LostFoundItem;
import java.awt.*;
import java.time.LocalDate;
import javax.swing.*;

/** lost_found.php - report a lost item and see your earlier reports. */
public class LostFoundView extends BaseView {

    public LostFoundView(Navigator nav) {
        super(nav, "Lost & Found", "Report lost items or check if your item has been found");
    }

    @Override
    protected void build() {
        JPanel col = new JPanel();
        col.setOpaque(false);
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));

        JTextField item = UI.textField();
        JTextArea desc = UI.textArea(4);
        JSpinner date = UI.dateSpinner(LocalDate.now());
        JTextField where = UI.textField();

        UI.RoundedPanel card = UI.formCard(520);
        JLabel h = UI.label("Report Lost Item", Font.BOLD, 22, UI.DARK);
        h.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(h);
        card.add(Box.createVerticalStrut(16));
        card.add(UI.formRow("Item name", item));
        card.add(UI.formRow("Description (colour, brand, etc.)", new JScrollPane(desc)));
        card.add(UI.formRow("Date lost", date));
        card.add(UI.formRow("Where was it lost?", where));
        JButton submit = UI.primary("Submit Report", () -> {
            if (item.getText().trim().isEmpty() || desc.getText().trim().isEmpty() || where.getText().trim().isEmpty()) {
                UI.error(this, "Please fill in all fields.");
                return;
            }
            DataStore.get().createLostFound(Session.currentUser.getId(), item.getText().trim(),
                    desc.getText().trim(), UI.toLocalDate(date), where.getText().trim());
            UI.info(this, "Report submitted successfully!");
            onShow();   // refresh the list below
        });
        UI.fullWidth(submit);
        card.add(submit);
        col.add(card);

        java.util.List<LostFoundItem> mine = DataStore.get().getLostFoundByUser(Session.currentUser.getId());
        if (!mine.isEmpty()) {
            col.add(Box.createVerticalStrut(24));
            JLabel t = UI.label("My Reports", Font.BOLD, 18, UI.DARK);
            t.setAlignmentX(Component.CENTER_ALIGNMENT);
            col.add(t);
            col.add(Box.createVerticalStrut(10));
            for (LostFoundItem i : mine) {
                UI.RoundedPanel r = UI.card(12);
                r.add(UI.label(i.getItemName() + "  -  " + i.getStatus().toUpperCase(), Font.BOLD, 14, UI.TEXT));
                r.add(UI.label(i.getLocation() + " | " + i.getDateLost().format(DMY), Font.PLAIN, 12, UI.MUTED));
                r.setPreferredSize(new Dimension(520, 70));
                r.setMaximumSize(new Dimension(520, 70));
                col.add(r);
                col.add(Box.createVerticalStrut(8));
            }
        }
        setBody(col);
    }
}
