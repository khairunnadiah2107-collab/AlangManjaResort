package com.alangmanja.view;

import com.alangmanja.data.DataStore;
import com.alangmanja.model.User;
import java.awt.*;
import javax.swing.*;

/** login.php - Customer login (left) and Admin login (right) on ONE page. */
public class LoginView extends BaseView {

    private HintField custEmail;
    private HintPassword custPass;
    private HintField adminUser;
    private HintPassword adminPass;

    public LoginView(Navigator nav) {
        super(nav, "Welcome Back!", "Sign in to Alang Manja Resort");
    }

    @Override
    protected void build() {
        custEmail = new HintField("Enter your email");
        custPass = new HintPassword("Enter your password");
        adminUser = new HintField("Enter username");
        adminPass = new HintPassword("Enter your password");

        custEmail.addActionListener(e -> custPass.requestFocusInWindow());
        custPass.addActionListener(e -> doCustomerLogin());
        adminUser.addActionListener(e -> adminPass.requestFocusInWindow());
        adminPass.addActionListener(e -> doAdminLogin());

        JPanel both = new JPanel(new GridLayout(1, 2, 30, 0));
        both.setOpaque(false);
        both.add(customerCard());
        both.add(adminCard());
        setBody(both);
    }

    // ------------------------------------------------------------------ left: customer
    private JComponent customerCard() {
        UI.RoundedPanel card = UI.formCard(420);
        card.add(centered(UI.pill("CUSTOMER", UI.GREEN, Color.WHITE)));
        card.add(Box.createVerticalStrut(10));
        card.add(centered(UI.label("Customer Login", Font.BOLD, 24, UI.DARK)));
        card.add(Box.createVerticalStrut(22));
        card.add(UI.formRow("Email", custEmail));
        card.add(UI.formRow("Password", custPass));
        card.add(Box.createVerticalStrut(6));
        JButton login = UI.primary("Customer Login", this::doCustomerLogin);
        UI.fullWidth(login);
        card.add(login);
        card.add(Box.createVerticalStrut(18));

        JPanel reg = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        reg.setOpaque(false);
        reg.add(UI.label("New guest?", Font.PLAIN, 13, UI.MUTED));
        reg.add(UI.link("Register account", () -> nav.show(Pages.REGISTER)));
        UI.fullWidth(reg);
        card.add(reg);
        card.add(Box.createVerticalStrut(14));
        card.add(centered(UI.label("Demo: demo@alangmanja.com / demo123", Font.PLAIN, 11, UI.MUTED)));
        return card;
    }

    // ------------------------------------------------------------------ right: admin
    private JComponent adminCard() {
        UI.RoundedPanel card = UI.formCard(420);
        card.add(centered(UI.pill("ADMIN", UI.DARK, UI.CREAM)));
        card.add(Box.createVerticalStrut(10));
        card.add(centered(UI.label("Admin Login", Font.BOLD, 24, UI.DARK)));
        card.add(Box.createVerticalStrut(22));
        card.add(UI.formRow("Admin Username", adminUser));
        card.add(UI.formRow("Password", adminPass));
        card.add(Box.createVerticalStrut(6));
        JButton login = UI.make("Admin Login", UI.TAN, UI.TEXT, 15, 11, 30, this::doAdminLogin);
        UI.fullWidth(login);
        card.add(login);
        card.add(Box.createVerticalStrut(18));
        card.add(centered(UI.label("Authorized personnel only", Font.BOLD, 13, UI.RED)));
        card.add(Box.createVerticalStrut(14));
        card.add(centered(UI.label("Demo: admin / admin123", Font.PLAIN, 11, UI.MUTED)));
        return card;
    }

    // ------------------------------------------------------------------ login logic
    private void doCustomerLogin() {
        String mail = custEmail.getText().trim();
        String pw = new String(custPass.getPassword());
        if (mail.isEmpty() || pw.isEmpty()) {
            UI.error(this, "Please enter your email and password.");
            return;
        }
        User u = DataStore.get().loginCustomer(mail, pw);
        if (u == null) {
            UI.error(this, "Invalid customer email or password!");
            return;
        }
        Session.currentUser = u;
        nav.refreshHeader();
        nav.show(Pages.DASHBOARD);
    }

    private void doAdminLogin() {
        String user = adminUser.getText().trim();
        String pw = new String(adminPass.getPassword());
        if (user.isEmpty() || pw.isEmpty()) {
            UI.error(this, "Please enter the admin username and password.");
            return;
        }
        User u = DataStore.get().loginAdmin(user, pw);
        if (u == null) {
            UI.error(this, "Invalid admin username or password!");
            return;
        }
        Session.currentUser = u;
        nav.refreshHeader();
        nav.show(Pages.ADMIN);
    }

    private JComponent centered(JComponent c) {
        c.setAlignmentX(Component.CENTER_ALIGNMENT);
        return c;
    }

    // ------------------------------------------------------------------ text boxes with grey hint text
    private static void paintHint(Graphics g, JTextField f, String hint, boolean empty) {
        if (!empty || f.isFocusOwner()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(new Color(0x9aab9a));
        g2.setFont(f.getFont());
        Insets in = f.getInsets();
        g2.drawString(hint, in.left, in.top + g2.getFontMetrics().getAscent() + 1);
        g2.dispose();
    }

    private static class HintField extends JTextField {

        private final String hint;

        HintField(String hint) {
            this.hint = hint;
            UI.styleInput(this);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            paintHint(g, this, hint, getText().isEmpty());
        }
    }

    private static class HintPassword extends JPasswordField {

        private final String hint;

        HintPassword(String hint) {
            this.hint = hint;
            UI.styleInput(this);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            paintHint(g, this, hint, getPassword().length == 0);
        }
    }
}
