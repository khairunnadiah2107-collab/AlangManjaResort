package com.alangmanja.view;

import com.alangmanja.data.DataStore;
import com.alangmanja.model.User;
import java.awt.*;
import javax.swing.*;

/** register.php */
public class RegisterView extends BaseView {

    public RegisterView(Navigator nav) {
        super(nav, "Create Account", "Join Alang Manja Resort and start booking");
    }

    @Override
    protected void build() {
        JTextField name = UI.textField();
        JTextField ic = UI.textField();
        JTextField phone = UI.textField();
        JTextField email = UI.textField();
        JPasswordField pass = UI.passwordField();
        JPasswordField confirm = UI.passwordField();

        UI.RoundedPanel card = UI.formCard(480);
        card.add(UI.formRow("Full Name", name));
        card.add(UI.formRow("IC Number (12 digits, no dashes)", ic));
        card.add(UI.formRow("Phone Number", phone));
        card.add(UI.formRow("Email", email));
        card.add(UI.formRow("Password (min. 6 characters)", pass));
        card.add(UI.formRow("Confirm Password", confirm));

        JButton submit = UI.primary("Register", () -> {
            String n = name.getText().trim();
            String i = ic.getText().trim();
            String p = phone.getText().trim().replaceAll("[\\s-]", "");
            String e = email.getText().trim();
            String pw = new String(pass.getPassword());
            String cf = new String(confirm.getPassword());

            if (n.isEmpty() || i.isEmpty() || p.isEmpty() || e.isEmpty() || pw.isEmpty()) {
                UI.error(this, "Please fill in all fields.");
            } else if (!i.matches("\\d{12}")) {
                UI.error(this, "Please enter a valid IC number (12 digits)!");
            } else if (!p.matches("\\+?\\d{9,13}")) {
                UI.error(this, "Please enter a valid phone number.");
            } else if (!e.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
                UI.error(this, "Please enter a valid email address.");
            } else if (pw.length() < 6) {
                UI.error(this, "Password must be at least 6 characters!");
            } else if (!pw.equals(cf)) {
                UI.error(this, "Passwords do not match!");
            } else if (DataStore.get().findUserByEmail(e) != null) {
                UI.error(this, "Email already registered!");
            } else {
                User u = DataStore.get().createUser(n, i, p, e, pw);
                Session.currentUser = u;
                nav.refreshHeader();
                UI.info(this, "Registration successful. Welcome, " + u.getName() + "!");
                nav.show(Pages.DASHBOARD);
            }
        });
        UI.fullWidth(submit);
        card.add(Box.createVerticalStrut(6));
        card.add(submit);
        card.add(Box.createVerticalStrut(16));

        JPanel log = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        log.setOpaque(false);
        log.add(UI.label("Already have an account?", Font.PLAIN, 13, UI.MUTED));
        log.add(UI.link("Login", () -> nav.show(Pages.LOGIN)));
        UI.fullWidth(log);
        card.add(log);
        setBody(card);
    }
}
