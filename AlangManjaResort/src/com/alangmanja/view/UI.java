package com.alangmanja.view;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

/** Shared colours, fonts and small component factories (the "style.css" of the Java version). */
public final class UI {

    // ----- colours taken from style.css
    public static final Color DARK = new Color(0x1a3a1a);
    public static final Color GREEN = new Color(0x2d5a27);
    public static final Color BG = new Color(0xf0f4f0);
    public static final Color TAN = new Color(0xd4a373);
    public static final Color CREAM = new Color(0xf5e6c8);
    public static final Color MUTED = new Color(0x5a7a5a);
    public static final Color TEXT = new Color(0x1a2e1a);
    public static final Color LINE = new Color(0xe0e8e0);
    public static final Color RED = new Color(0xc0392b);

    public static final String FONT = "Segoe UI";

    public static Font font(int style, int size) {
        return new Font(FONT, style, size);
    }

    private UI() {
    }

    public static void installLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
        }
    }

    // ------------------------------------------------------------------ text helpers
    public static String esc(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /** Label that wraps its text at a fixed pixel width. */
    public static JLabel wrap(String text, int width, Color color, int size, boolean center) {
        JLabel l = new JLabel("<html><div style='width:" + width + "px;text-align:"
                + (center ? "center" : "left") + "'>" + esc(text) + "</div></html>");
        l.setFont(font(Font.PLAIN, size));
        l.setForeground(color);
        l.setAlignmentX(center ? Component.CENTER_ALIGNMENT : Component.LEFT_ALIGNMENT);
        return l;
    }

    public static JLabel label(String text, int style, int size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font(style, size));
        l.setForeground(color);
        return l;
    }

    public static String money(double v) {
        return String.format("RM%,.2f", v);
    }

    // ------------------------------------------------------------------ buttons
    public static class RoundedButton extends JButton {

        private final Color base;
        private boolean hover;

        RoundedButton(String text, Color bg, Color fg, int size, int padV, int padH) {
            super(text);
            this.base = bg;
            setForeground(fg);
            setFont(font(Font.BOLD, size));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(padV, padH, padV, padH));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color c = !isEnabled() ? new Color(0xbbbbbb) : (hover ? base.darker() : base);
            g2.setColor(c);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Tan call-to-action button ("btn" in CSS). */
    public static JButton accent(String text, Runnable action) {
        return make(text, TAN, TEXT, 15, 11, 30, action);
    }

    /** Green primary button. */
    public static JButton primary(String text, Runnable action) {
        return make(text, GREEN, Color.WHITE, 15, 11, 30, action);
    }

    public static JButton small(String text, Color bg, Runnable action) {
        return make(text, bg, bg.equals(TAN) ? TEXT : Color.WHITE, 12, 6, 16, action);
    }

    public static JButton make(String text, Color bg, Color fg, int size, int padV, int padH, Runnable action) {
        JButton b = new RoundedButton(text, bg, fg, size, padV, padH);
        if (action != null) {
            b.addActionListener(e -> action.run());
        }
        return b;
    }

    /** Text that looks like a hyperlink. */
    public static JLabel link(String text, Runnable action) {
        JLabel l = label(text, Font.BOLD, 13, GREEN);
        l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        l.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                action.run();
            }
        });
        return l;
    }

    // ------------------------------------------------------------------ containers
    public static class RoundedPanel extends JPanel {

        private final int arc;

        public RoundedPanel(int arc) {
            this.arc = arc;
            setOpaque(false);
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(0, 0, 0, 14));
            g2.fillRoundRect(2, 4, getWidth() - 4, getHeight() - 4, arc, arc);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth() - 4, getHeight() - 4, arc, arc);
            g2.dispose();
        }
    }

    /** White rounded card with Y_AXIS layout and padding. */
    public static RoundedPanel card(int padding) {
        RoundedPanel p = new RoundedPanel(20);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(padding, padding, padding + 4, padding + 4));
        return p;
    }

    /** Form card with a fixed width. */
    public static RoundedPanel formCard(int width) {
        RoundedPanel p = new RoundedPanel(20) {
            @Override
            public Dimension getPreferredSize() {
                Dimension d = super.getPreferredSize();
                d.width = width;
                return d;
            }
        };
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(35, 40, 40, 44));
        return p;
    }

    public static JPanel banner(String title, String subtitle) {
        JPanel p = new GradientPanel(DARK, GREEN);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(45, 30, 45, 30));
        JLabel t = label(title, Font.BOLD, 38, Color.WHITE);
        t.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel s = label(subtitle, Font.PLAIN, 18, new Color(255, 255, 255, 220));
        s.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(t);
        p.add(Box.createVerticalStrut(8));
        p.add(s);
        return p;
    }

    public static JPanel footer() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER));
        p.setBackground(DARK);
        p.setBorder(new EmptyBorder(14, 0, 14, 0));
        p.add(label("\u00A9 2026 Alang Manja Resort | All Rights Reserved", Font.PLAIN, 13, CREAM));
        return p;
    }

    public static class GradientPanel extends JPanel {

        private final Color a, b;

        public GradientPanel(Color a, Color b) {
            this.a = a;
            this.b = b;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(new GradientPaint(0, 0, a, getWidth(), getHeight(), b));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    /** Coloured strip on top of cards (replaces the emoji icons). */
    public static JLabel typeTag(String type) {
        Color c;
        switch (type == null ? "" : type.toLowerCase()) {
            case "chalet":
                c = new Color(0x2d5a27);
                break;
            case "campsite":
                c = new Color(0x8a6d3b);
                break;
            case "gazebo":
                c = new Color(0x3b7a8a);
                break;
            default:
                c = new Color(0x6a5acd);
        }
        JLabel l = label(type.toUpperCase(), Font.BOLD, 11, Color.WHITE);
        l.setOpaque(true);
        l.setBackground(c);
        l.setBorder(new EmptyBorder(4, 14, 4, 14));
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        return l;
    }

    /** Small coloured pill (booking status). */
    public static JLabel pill(String text, Color bg, Color fg) {
        JLabel l = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setOpaque(false);
        l.setBackground(bg);
        l.setForeground(fg);
        l.setFont(font(Font.BOLD, 11));
        l.setBorder(new EmptyBorder(4, 12, 4, 12));
        return l;
    }

    public static JLabel statusPill(String status) {
        Color bg, fg;
        switch (status) {
            case "pending":
                bg = new Color(0xfff3cd);
                fg = new Color(0x856404);
                break;
            case "under_review":
                bg = new Color(0xcce5ff);
                fg = new Color(0x004085);
                break;
            case "confirmed":
                bg = new Color(0xd4edda);
                fg = new Color(0x155724);
                break;
            case "rejected":
                bg = new Color(0xf8d7da);
                fg = new Color(0x721c24);
                break;
            case "checked_in":
                bg = new Color(0xd1ecf1);
                fg = new Color(0x0c5460);
                break;
            default:
                bg = new Color(0xe2e3e5);
                fg = new Color(0x383d41);
        }
        String t = status.replace('_', ' ');
        return pill(Character.toUpperCase(t.charAt(0)) + t.substring(1), bg, fg);
    }

    /** Responsive-ish grid of cards (fills the last row with blanks so cards keep their width). */
    public static JPanel cardGrid(List<? extends JComponent> cards, int cols) {
        JPanel grid = new JPanel(new GridLayout(0, cols, 25, 25));
        grid.setOpaque(false);
        for (JComponent c : cards) {
            grid.add(c);
        }
        while (grid.getComponentCount() % cols != 0) {
            JPanel blank = new JPanel();
            blank.setOpaque(false);
            grid.add(blank);
        }
        return grid;
    }

    // ------------------------------------------------------------------ form inputs
    public static void styleInput(JComponent c) {
        c.setFont(font(Font.PLAIN, 14));
        c.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(LINE, 2, true), new EmptyBorder(8, 12, 8, 12)));
    }

    public static JTextField textField() {
        JTextField f = new JTextField();
        styleInput(f);
        return f;
    }

    public static JPasswordField passwordField() {
        JPasswordField f = new JPasswordField();
        styleInput(f);
        return f;
    }

    public static JTextArea textArea(int rows) {
        JTextArea a = new JTextArea(rows, 20);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        styleInput(a);
        return a;
    }

    public static <T> JComboBox<T> combo() {
        JComboBox<T> c = new JComboBox<>();
        c.setFont(font(Font.PLAIN, 14));
        c.setBackground(Color.WHITE);
        return c;
    }

    /** Date picker built from a JSpinner (plain Swing has no calendar widget). */
    public static JSpinner dateSpinner(LocalDate initial) {
        SpinnerDateModel m = new SpinnerDateModel(toDate(initial), null, null, java.util.Calendar.DAY_OF_MONTH);
        JSpinner s = new JSpinner(m);
        s.setEditor(new JSpinner.DateEditor(s, "dd/MM/yyyy"));
        s.setFont(font(Font.PLAIN, 14));
        return s;
    }

    public static JSpinner timeSpinner() {
        SpinnerDateModel m = new SpinnerDateModel(new Date(), null, null, java.util.Calendar.MINUTE);
        JSpinner s = new JSpinner(m);
        s.setEditor(new JSpinner.DateEditor(s, "HH:mm"));
        s.setFont(font(Font.PLAIN, 14));
        return s;
    }

    public static JSpinner numberSpinner(int value, int min, int max) {
        JSpinner s = new JSpinner(new SpinnerNumberModel(value, min, max, 1));
        s.setFont(font(Font.PLAIN, 14));
        return s;
    }

    public static Date toDate(LocalDate d) {
        return Date.from(d.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    public static LocalDate toLocalDate(JSpinner s) {
        return ((Date) s.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    public static java.time.LocalTime toLocalTime(JSpinner s) {
        return ((Date) s.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalTime().withSecond(0).withNano(0);
    }

    /** Label on top, input below, as one vertical block. */
    public static JPanel formRow(String label, JComponent input) {
        JPanel row = new JPanel();
        row.setOpaque(false);
        row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
        row.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel l = label(label, Font.BOLD, 13, TEXT);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        input.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.add(l);
        row.add(Box.createVerticalStrut(5));
        row.add(input);
        row.add(Box.createVerticalStrut(14));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height + 4));
        return row;
    }

    public static void fullWidth(JComponent c) {
        c.setAlignmentX(Component.CENTER_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
    }

    // ------------------------------------------------------------------ dialogs
    public static void info(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Alang Manja Resort", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void error(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Please check", JOptionPane.WARNING_MESSAGE);
    }

    // ------------------------------------------------------------------ images
    public static BufferedImage loadImage(String resourcePath) {
        try (java.io.InputStream in = UI.class.getResourceAsStream(resourcePath)) {
            return in == null ? null : javax.imageio.ImageIO.read(in);
        } catch (Exception e) {
            return null;
        }
    }

    /** Standard info card used by Home, Accommodation, Activities and Promotions. */
    public static RoundedPanel infoCard(String tag, String title, String desc, String priceLine, JComponent bottom) {
        RoundedPanel c = card(24);
        if (tag != null) {
            c.add(typeTag(tag));
            c.add(Box.createVerticalStrut(14));
        }
        JLabel t = label(title, Font.BOLD, 19, DARK);
        t.setAlignmentX(Component.CENTER_ALIGNMENT);
        c.add(t);
        c.add(Box.createVerticalStrut(8));
        c.add(wrap(desc, 230, MUTED, 14, true));
        if (priceLine != null) {
            c.add(Box.createVerticalStrut(10));
            JLabel p = label(priceLine, Font.BOLD, 18, GREEN);
            p.setAlignmentX(Component.CENTER_ALIGNMENT);
            c.add(p);
        }
        c.add(Box.createVerticalGlue());
        if (bottom != null) {
            c.add(Box.createVerticalStrut(14));
            bottom.setAlignmentX(Component.CENTER_ALIGNMENT);
            c.add(bottom);
        }
        return c;
    }
}
