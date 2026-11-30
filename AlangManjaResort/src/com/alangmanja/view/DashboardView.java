package com.alangmanja.view;

import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

/** dashboard.php - shortcuts for a logged-in guest. */
public class DashboardView extends BaseView {

    public DashboardView(Navigator nav) {
        super(nav, null, null);
    }

    @Override
    protected JComponent buildTop() {
        String name = Session.currentUser == null ? "" : Session.currentUser.getName();
        return UI.banner("Welcome, " + name, "What would you like to do today?");
    }

    @Override
    protected void build() {
        List<JComponent> cards = new ArrayList<>();
        cards.add(tile("My Bookings", "Track reservations, pay and leave reviews.", "View Bookings", Pages.BOOKINGS));
        cards.add(tile("Book a Stay", "Chalets, campsites and gazebos by the river.", "Accommodation", Pages.ACCOMMODATION));
        cards.add(tile("BBQ Packages", "Add a BBQ set to your confirmed stay.", "Book BBQ", Pages.BBQ));
        cards.add(tile("Activities", "Kayaking, hiking, campfire nights and more.", "Explore", Pages.ACTIVITIES));
        cards.add(tile("Promotions", "Special deals and discounts for guests.", "See Deals", Pages.PROMOTIONS));
        cards.add(tile("My Profile", "Update your name, phone and email.", "Edit Profile", Pages.PROFILE));
        setBody(UI.cardGrid(cards, 3));
    }

    private JComponent tile(String title, String text, String button, String page) {
        return UI.infoCard(null, title, text, null, UI.accent(button, () -> nav.show(page)));
    }
}
