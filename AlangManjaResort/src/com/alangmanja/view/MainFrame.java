package com.alangmanja.view;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** The one and only window. Top = menu bar (header.php), centre = the current page. */
public class MainFrame extends JFrame implements Navigator {

    private final CardLayout cards = new CardLayout();
    private final JPanel stage = new JPanel(cards);
    private final JPanel header = new UI.GradientPanel(UI.DARK, UI.GREEN);
    private final Map<String, BaseView> views = new HashMap<>();

    public MainFrame() {
        super("Alang Manja Resort - Booking System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 820);
        setMinimumSize(new Dimension(1050, 650));
        setLocationRelativeTo(null);

        header.setLayout(new BorderLayout());
        header.setBorder(new EmptyBorder(12, 40, 12, 40));

        register(Pages.HOME, new HomeView(this));
        register(Pages.LOGIN, new LoginView(this));
        register(Pages.REGISTER, new RegisterView(this));
        register(Pages.DASHBOARD, new DashboardView(this));
        register(Pages.ACCOMMODATION, new AccommodationView(this));
        register(Pages.RESERVATION, new ReservationView(this));
        register(Pages.PAYMENT, new PaymentView(this));
        register(Pages.BOOKINGS, new BookingsView(this));
        register(Pages.ACTIVITIES, new ActivitiesView(this));
        register(Pages.BBQ, new BbqBookingView(this));
        register(Pages.PROMOTIONS, new PromotionsView(this));
        register(Pages.LOSTFOUND, new LostFoundView(this));
        register(Pages.REVIEW, new ReviewView(this));
        register(Pages.PROFILE, new ProfileView(this));
        register(Pages.ADMIN, new AdminDashboardView(this));

        setLayout(new BorderLayout());
        add(header, BorderLayout.NORTH);
        add(stage, BorderLayout.CENTER);

        refreshHeader();
        show(Pages.HOME);
    }

    private void register(String name, BaseView v) {
        views.put(name, v);
        stage.add(v, name);
    }

    // ------------------------------------------------------------------ navigation
    @Override
    public void show(String page) {
        boolean publicPage = page.equals(Pages.HOME) || page.equals(Pages.LOGIN) || page.equals(Pages.REGISTER);
        if (!publicPage && !Session.isLoggedIn()) {
            page = Pages.LOGIN;                              // same as PHP: redirect to login.php
        } else if (page.equals(Pages.ADMIN) && !Session.isAdmin()) {
            UI.error(this, "This page is for resort staff only.");
            page = Pages.HOME;
        } else if (page.equals(Pages.RESERVATION) && Session.selectedAccommodation == null) {
            page = Pages.ACCOMMODATION;
        } else if ((page.equals(Pages.PAYMENT) || page.equals(Pages.REVIEW)) && Session.selectedBooking == null) {
            page = Pages.BOOKINGS;
        }
        views.get(page).onShow();
        cards.show(stage, page);
    }

    // ------------------------------------------------------------------ header (menu)
    @Override
    public void refreshHeader() {
        header.removeAll();

        JLabel logo = UI.label("Alang Manja Resort", Font.BOLD, 24, UI.CREAM);
        logo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logo.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                show(Pages.HOME);
            }
        });
        header.add(logo, BorderLayout.WEST);

        JPanel nav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 0));
        nav.setOpaque(false);
        nav.add(navLink("Home", Pages.HOME));
        if (Session.isLoggedIn()) {
            nav.add(navLink("Accommodation", Pages.ACCOMMODATION));
            nav.add(navLink("Activities", Pages.ACTIVITIES));
            nav.add(navLink("Promotions", Pages.PROMOTIONS));
            nav.add(navLink("Lost & Found", Pages.LOSTFOUND));
            nav.add(navLink("My Bookings", Pages.BOOKINGS));
            nav.add(navLink("Dashboard", Pages.DASHBOARD));
            if (Session.isAdmin()) {
                nav.add(navLink("Admin", Pages.ADMIN));
            }
            nav.add(Box.createHorizontalStrut(8));
            nav.add(UI.small("Logout", UI.TAN, () -> {
                Session.logout();
                refreshHeader();
                show(Pages.HOME);
            }));
        } else {
            nav.add(navLink("Login", Pages.LOGIN));
            nav.add(UI.small("Register", UI.TAN, () -> show(Pages.REGISTER)));
        }
        header.add(nav, BorderLayout.EAST);
        header.revalidate();
        header.repaint();
    }

    private JLabel navLink(String text, String page) {
        JLabel l = UI.label(text, Font.BOLD, 14, new Color(0xe8f0e8));
        l.setBorder(new EmptyBorder(8, 11, 8, 11));
        l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        l.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                show(page);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                l.setForeground(UI.TAN);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                l.setForeground(new Color(0xe8f0e8));
            }
        });
        return l;
    }
}
