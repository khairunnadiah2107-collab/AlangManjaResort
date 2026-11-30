package com.alangmanja.view;

import com.alangmanja.data.DataStore;
import com.alangmanja.model.Booking;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;

/** review.php - 1 to 5 star rating + comment for a confirmed booking. */
public class ReviewView extends BaseView {

    public ReviewView(Navigator nav) {
        super(nav, "Write a Review", "Share your experience at Alang Manja Resort");
    }

    @Override
    protected void build() {
        Booking b = Session.selectedBooking;
        UI.RoundedPanel card = UI.formCard(500);
        JLabel h = UI.label("Your Feedback  (" + b.getBookingCode() + ")", Font.BOLD, 20, UI.DARK);
        h.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(h);
        card.add(Box.createVerticalStrut(18));

        if (DataStore.get().findReviewByBooking(b.getId()) != null) {
            JLabel done = UI.label("You've already reviewed this booking!", Font.BOLD, 16, UI.GREEN);
            done.setAlignmentX(Component.CENTER_ALIGNMENT);
            card.add(done);
            card.add(Box.createVerticalStrut(6));
            card.add(UI.wrap("Thank you for your feedback.", 400, UI.MUTED, 14, true));
            card.add(Box.createVerticalStrut(18));
            JButton back = UI.accent("Back to My Bookings", () -> nav.show(Pages.BOOKINGS));
            back.setAlignmentX(Component.CENTER_ALIGNMENT);
            card.add(back);
            setBody(card);
            return;
        }

        StarRating stars = new StarRating();
        JLabel l = UI.label("Rating (1-5 stars)", Font.BOLD, 13, UI.TEXT);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(l);
        stars.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(stars);
        card.add(Box.createVerticalStrut(14));

        JTextArea comment = UI.textArea(5);
        card.add(UI.formRow("Your comment", new JScrollPane(comment)));
        JButton submit = UI.primary("Submit Review", () -> {
            if (stars.getRating() == 0) {
                UI.error(this, "Please choose a star rating.");
            } else if (comment.getText().trim().isEmpty()) {
                UI.error(this, "Please write a short comment.");
            } else {
                DataStore.get().createReview(Session.currentUser.getId(), b.getId(),
                        stars.getRating(), comment.getText().trim());
                UI.info(this, "Thank you for your review!");
                nav.show(Pages.BOOKINGS);
            }
        });
        UI.fullWidth(submit);
        card.add(submit);
        setBody(card);
    }

    /** Clickable 5-star control. */
    static class StarRating extends JPanel {

        private int rating = 0;
        private final JLabel[] stars = new JLabel[5];

        StarRating() {
            setOpaque(false);
            setLayout(new FlowLayout(FlowLayout.CENTER, 6, 0));
            for (int i = 0; i < 5; i++) {
                final int value = i + 1;
                stars[i] = UI.label("\u2605", Font.PLAIN, 36, new Color(0xcccccc));
                stars[i].setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                stars[i].addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        rating = value;
                        paintStars();
                    }
                });
                add(stars[i]);
            }
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        }

        private void paintStars() {
            for (int i = 0; i < 5; i++) {
                stars[i].setForeground(i < rating ? new Color(0xf5b301) : new Color(0xcccccc));
            }
        }

        int getRating() {
            return rating;
        }
    }
}
