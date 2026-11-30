package com.alangmanja.view;

import java.awt.*;
import java.time.format.DateTimeFormatter;
import javax.swing.*;

/**
 * Parent of every page. Gives each page: [banner/hero] + [content] + [footer] inside a scroll pane.
 * Subclasses only write build() (the page body) and, optionally, buildTop().
 * build() runs every time the page is shown, so data is always fresh.
 */
public abstract class BaseView extends JPanel {

    protected static final DateTimeFormatter DMY = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    protected final Navigator nav;
    private final String title;
    private final String subtitle;
    private final JPanel top = new JPanel(new BorderLayout());
    private final JPanel content = new JPanel(new GridBagLayout());
    private final JScrollPane scroll;

    protected BaseView(Navigator nav, String title, String subtitle) {
        this.nav = nav;
        this.title = title;
        this.subtitle = subtitle;

        ScrollPanel root = new ScrollPanel(new BorderLayout());
        root.setBackground(UI.BG);
        top.setOpaque(false);
        content.setOpaque(false);
        root.add(top, BorderLayout.NORTH);
        root.add(content, BorderLayout.CENTER);
        root.add(UI.footer(), BorderLayout.SOUTH);

        scroll = new JScrollPane(root);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.getViewport().setBackground(UI.BG);

        setLayout(new BorderLayout());
        add(scroll, BorderLayout.CENTER);
    }

    /** Page body. Call setBody(...) once. */
    protected abstract void build();

    /** Banner at the top of the page. Override to change it (e.g. Home hero). */
    protected JComponent buildTop() {
        return title == null ? null : UI.banner(title, subtitle);
    }

    /** Called by MainFrame each time this page becomes visible. */
    public void onShow() {
        top.removeAll();
        JComponent t = buildTop();
        if (t != null) {
            top.add(t, BorderLayout.CENTER);
        }
        content.removeAll();
        build();
        revalidate();
        repaint();
        SwingUtilities.invokeLater(() -> scroll.getVerticalScrollBar().setValue(0));
    }

    /** Put the page content in the middle of the window. */
    protected void setBody(JComponent body) {
        setBody(body, false, 40);
    }

    protected void setBody(JComponent body, boolean stretchWidth, int sidePadding) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.NORTH;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.fill = stretchWidth ? GridBagConstraints.HORIZONTAL : GridBagConstraints.NONE;
        gbc.insets = new Insets(40, sidePadding, 50, sidePadding);
        content.add(body, gbc);
    }

    /** Panel that follows the viewport width (so layouts never scroll sideways). */
    private static class ScrollPanel extends JPanel implements Scrollable {

        ScrollPanel(LayoutManager lm) {
            super(lm);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle r, int o, int d) {
            return 18;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle r, int o, int d) {
            return 100;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return getParent() instanceof JViewport
                    && getParent().getHeight() > getPreferredSize().height;
        }
    }
}
