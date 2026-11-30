package com.alangmanja.view;

import com.alangmanja.data.DataStore;
import com.alangmanja.model.Promotion;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

/** promotions.php */
public class PromotionsView extends BaseView {

    public PromotionsView(Navigator nav) {
        super(nav, "Promotions", "Special deals and discounts for our guests");
    }

    @Override
    protected void build() {
        List<Promotion> promos = DataStore.get().getActivePromotions();
        if (promos.isEmpty()) {
            setBody(UI.label("No active promotions at the moment.", Font.PLAIN, 16, UI.MUTED));
            return;
        }
        List<JComponent> cards = new ArrayList<>();
        for (Promotion p : promos) {
            UI.RoundedPanel c = UI.card(24);
            c.add(UI.pill(p.getDiscountPercent() + "% OFF", new Color(0xc0392b), Color.WHITE));
            c.add(Box.createVerticalStrut(12));
            JLabel t = UI.label(p.getTitle(), Font.BOLD, 19, UI.DARK);
            c.add(t);
            c.add(Box.createVerticalStrut(8));
            c.add(UI.wrap(p.getDescription(), 230, UI.MUTED, 14, false));
            if (p.getValidUntil() != null) {
                c.add(Box.createVerticalStrut(10));
                c.add(UI.label("Valid until: " + p.getValidUntil().format(java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy")),
                        Font.BOLD, 13, UI.GREEN));
            }
            c.add(Box.createVerticalGlue());
            c.add(Box.createVerticalStrut(14));
            JButton b = UI.accent("Book Now", () -> nav.show(Pages.ACCOMMODATION));
            c.add(b);
            for (Component k : c.getComponents()) {
                ((JComponent) k).setAlignmentX(Component.LEFT_ALIGNMENT);
            }
            cards.add(c);
        }
        setBody(UI.cardGrid(cards, 3));
    }
}
