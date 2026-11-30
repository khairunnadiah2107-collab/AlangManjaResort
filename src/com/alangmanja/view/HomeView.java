package com.alangmanja.view;

import com.alangmanja.data.DataStore;
import com.alangmanja.model.Accommodation;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

/** index.php - hero image + "Our Facilities". */
public class HomeView extends BaseView {

    private JPanel facilities;

    public HomeView(Navigator nav) {
        super(nav, null, null);
    }

    @Override
    protected JComponent buildTop() {
        return new Hero();
    }

    @Override
    protected void build() {
        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        JLabel h = UI.label("Our Facilities", Font.BOLD, 32, UI.DARK);
        h.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel sub = UI.label("Everything you need for the perfect getaway", Font.PLAIN, 16, UI.MUTED);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        box.add(h);
        box.add(Box.createVerticalStrut(6));
        box.add(sub);
        box.add(Box.createVerticalStrut(28));

        List<JComponent> cards = new ArrayList<>();
        int n = 0;
        for (Accommodation a : DataStore.get().getAccommodations()) {
            if (n++ == 3) {
                break;
            }
            cards.add(UI.infoCard(a.getType(), a.getName(), a.getDescription(), UI.money(a.getPrice()), null));
        }
        box.add(UI.cardGrid(cards, 3));
        facilities = box;
        setBody(box);
    }

    /** Hero section: photo + dark-green overlay + welcome text. */
    private class Hero extends JPanel {

        private final BufferedImage img = UI.loadImage("/images/alang_manja.jpg");

        Hero() {
            setLayout(new GridBagLayout());
            setPreferredSize(new Dimension(100, 520));

            JPanel box = new JPanel();
            box.setOpaque(false);
            box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
            JLabel t = UI.label("Welcome to Alang Manja Resort", Font.BOLD, 44, Color.WHITE);
            t.setAlignmentX(Component.CENTER_ALIGNMENT);
            JLabel p = UI.wrap("Experience nature, riverside recreation, chalets, BBQ facilities, "
                    + "and family activities in the heart of Gombak.", 640, Color.WHITE, 18, true);

            JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 0));
            btns.setOpaque(false);
            btns.add(UI.make("Book Now", UI.TAN, UI.TEXT, 17, 14, 42,
                    () -> nav.show(Session.isLoggedIn() ? Pages.ACCOMMODATION : Pages.LOGIN)));
            btns.add(UI.make("Explore", new Color(255, 255, 255, 70), Color.WHITE, 17, 14, 42, () -> {
                if (facilities != null) {
                    facilities.scrollRectToVisible(new Rectangle(0, 0, 10, facilities.getHeight() + 40));
                }
            }));
            box.add(t);
            box.add(Box.createVerticalStrut(16));
            box.add(p);
            box.add(Box.createVerticalStrut(30));
            box.add(btns);
            add(box);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            int w = getWidth(), h = getHeight();
            if (img != null) {   // "background-size: cover"
                double s = Math.max((double) w / img.getWidth(), (double) h / img.getHeight());
                int dw = (int) (img.getWidth() * s), dh = (int) (img.getHeight() * s);
                g2.drawImage(img, (w - dw) / 2, (h - dh) / 2, dw, dh, null);
            } else {
                g2.setPaint(new GradientPaint(0, 0, UI.DARK, w, h, UI.GREEN));
                g2.fillRect(0, 0, w, h);
            }
            g2.setPaint(new GradientPaint(0, 0, new Color(26, 58, 26, 170), w, h, new Color(45, 90, 39, 90)));
            g2.fillRect(0, 0, w, h);
            g2.dispose();
        }
    }
}
