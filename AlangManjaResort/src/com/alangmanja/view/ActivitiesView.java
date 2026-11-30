package com.alangmanja.view;

import com.alangmanja.data.DataStore;
import com.alangmanja.model.Activity;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

/** activities.php */
public class ActivitiesView extends BaseView {

    public ActivitiesView(Navigator nav) {
        super(nav, "Activities", "Fun adventures for everyone at Alang Manja Resort");
    }

    @Override
    protected void build() {
        List<JComponent> cards = new ArrayList<>();
        for (Activity a : DataStore.get().getActivities()) {
            JComponent bottom;
            if (a.isFree()) {
                bottom = UI.label("Included with your stay", Font.BOLD, 13, UI.GREEN);
            } else if (a.getName().equals("BBQ Session")) {
                bottom = UI.accent("Book Now", () -> nav.show(Pages.BBQ));
            } else {
                // TODO (team): the PHP link booking_activity.php was never created. Build this page in the next draft.
                bottom = UI.accent("Book Now", () -> UI.info(this,
                        a.getName() + " booking will be available in the next version.\nPlease ask the resort counter for now."));
            }
            cards.add(UI.infoCard(null, a.getName(), a.getDescription(),
                    a.isFree() ? "Free" : UI.money(a.getPrice()), bottom));
        }
        setBody(UI.cardGrid(cards, 3));
    }
}
