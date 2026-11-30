package com.alangmanja.view;

import com.alangmanja.data.DataStore;
import com.alangmanja.model.Accommodation;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

/** accommodation.php */
public class AccommodationView extends BaseView {

    public AccommodationView(Navigator nav) {
        super(nav, "Accommodation", "Choose your perfect stay at Alang Manja Resort");
    }

    @Override
    protected void build() {
        List<JComponent> cards = new ArrayList<>();
        for (Accommodation a : DataStore.get().getAccommodations()) {
            if (!a.isAvailable()) {
                continue;
            }
            cards.add(UI.infoCard(a.getType(), a.getName(),
                    a.getDescription() + " (Up to " + a.getCapacity() + " persons)",
                    UI.money(a.getPrice()) + " / night", UI.accent("Book Now", () -> {
                        Session.selectedAccommodation = a;
                        nav.show(Pages.RESERVATION);
                    })));
        }
        setBody(UI.cardGrid(cards, 3));
    }
}
