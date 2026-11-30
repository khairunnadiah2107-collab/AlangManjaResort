package com.alangmanja.view;

import com.alangmanja.data.DataStore;
import com.alangmanja.model.User;
import java.awt.*;
import javax.swing.*;

/** login.php */
public class LoginView extends BaseView {

    private JTextField email;
    private JPasswordField password;

    public LoginView(Navigator nav) {
        super(nav, "Login", "Welcome back to Alang Manja Resort");
    }

    @Override
    protected void build() {
        email = UI.textField();
        password = UI.passwordField();
        email.addActionListener(e -> password.requestFocusInWindow());
        password.addActionListener(e -> doLogin());

        UI.RoundedPanel card = UI.formCard(440);
        card.add(UI.formRow("Email", email));
        card.add(UI.formRow("Password", password));
        card.add(Box.createVerticalStrut(6));
        JButton login = UI.primary("Login", this::doLogin);
        UI.fullWidth(login);
        card.add(login);
        card.add(Box.createVerticalStrut(16));

        JPanel reg = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        reg.setOpaque(false);
        reg.add(UI.label("Don't have an account?", Font.PLAIN, 13, UI.MUTED));
        reg.add(UI.link("Register here", () -> nav.show(Pages.REGISTER)));
        UI.fullWidth(reg);
        card.add(reg);

        card.add(Box.createVerticalStrut(14));
        JLabel hint = UI.wrap("Draft demo accounts: demo@alangmanja.com / demo123 (guest), "
                + "admin@alangmanja.com / admin123 (staff)", 360, UI.MUTED, 11, true);
        card.add(hint);
        setBody(card);
    }

    private void doLogin() {
        String mail = email.getText().trim();
        String pw = new String(password.getPassword());
        if (mail.isEmpty() || pw.isEmpty()) {
            UI.error(this, "Please enter your email and password.");
            return;
        }
        User u = DataStore.get().login(mail, pw);
        if (u == null) {
            UI.error(this, "Invalid email or password!");
            return;
        }
        Session.currentUser = u;
        nav.refreshHeader();
        nav.show(Session.isAdmin() ? Pages.ADMIN : Pages.DASHBOARD);
    }
}
