package com.alangmanja.view;

import com.alangmanja.data.DataStore;
import com.alangmanja.model.User;
import java.awt.*;
import javax.swing.*;

/** profile.php */
public class ProfileView extends BaseView {

    public ProfileView(Navigator nav) {
        super(nav, "My Profile", "Update your personal information");
    }

    @Override
    protected void build() {
        User u = Session.currentUser;
        JTextField name = UI.textField();
        name.setText(u.getName());
        JTextField ic = UI.textField();
        ic.setText(u.getIcNumber());
        ic.setEditable(false);
        ic.setBackground(new Color(0xf0f4f0));
        JTextField phone = UI.textField();
        phone.setText(u.getPhone());
        JTextField email = UI.textField();
        email.setText(u.getEmail());

        UI.RoundedPanel card = UI.formCard(500);
        JLabel h = UI.label("Edit Profile", Font.BOLD, 22, UI.DARK);
        h.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(h);
        card.add(Box.createVerticalStrut(16));
        card.add(UI.formRow("Full name", name));
        card.add(UI.formRow("IC number (cannot be changed)", ic));
        card.add(UI.formRow("Phone", phone));
        card.add(UI.formRow("Email", email));

        JButton save = UI.primary("Update Profile", () -> {
            if (name.getText().trim().isEmpty() || phone.getText().trim().isEmpty() || email.getText().trim().isEmpty()) {
                UI.error(this, "Please fill in all fields.");
            } else if (!DataStore.get().updateUser(u.getId(), name.getText().trim(),
                    phone.getText().trim(), email.getText().trim())) {
                UI.error(this, "Email already used by another account!");
            } else {
                UI.info(this, "Profile updated successfully!");
                nav.refreshHeader();
                nav.show(Pages.DASHBOARD);
            }
        });
        UI.fullWidth(save);
        card.add(save);
        card.add(Box.createVerticalStrut(14));
        JLabel back = UI.link("Back to Dashboard", () -> nav.show(Pages.DASHBOARD));
        back.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(back);
        setBody(card);
    }
}
