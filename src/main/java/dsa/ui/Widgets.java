package dsa.ui;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;

/** Small factory for the styled building blocks used across the interface. */
public final class Widgets {

    private Widgets() {
    }

    /** Button styles. */
    public enum Kind { PRIMARY, SECONDARY, GHOST }

    public static JButton button(String text, Kind kind) {
        JButton button = new JButton(text);
        button.setUI(new FlatButtonUI(kind));
        button.setFont(Theme.font(Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setOpaque(false);
        button.setRolloverEnabled(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        button.setForeground(kind == Kind.PRIMARY ? Color.WHITE : Theme.TEXT);
        return button;
    }

    /** A button with a line icon before its text; an empty text gives an icon-only button. */
    public static JButton button(String text, Kind kind, Icons.Glyph glyph) {
        JButton button = button(text, kind);
        javax.swing.Icon icon = Icons.of(glyph, kind == Kind.PRIMARY ? Color.WHITE : Theme.ACCENT);
        button.setIcon(icon);
        button.setDisabledIcon(icon);
        button.setIconTextGap(8);
        if (text.isEmpty()) {
            button.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        }
        return button;
    }

    /** Swaps a scroll pane's outline to show whether the text inside it is valid. */
    public static void markScroll(JComponent scroll, boolean error) {
        scroll.setBorder(new RoundBorder(error ? Theme.ERROR : Theme.BORDER, 10));
    }

    /** Swaps a code field's outline to show whether its content is valid. */
    public static void markField(JComponent field, boolean error) {
        field.setBorder(BorderFactory.createCompoundBorder(new RoundBorder(error ? Theme.ERROR : Theme.BORDER, 10),
                BorderFactory.createEmptyBorder(9, 12, 9, 12)));
    }

    /** A white rounded panel with a title row and the given content. */
    public static JPanel card(String title, String subtitle, JComponent content, JComponent... actions) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Theme.SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(new RoundBorder(Theme.BORDER, Theme.RADIUS),
                BorderFactory.createEmptyBorder(14, 16, 16, 16)));

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.font(Font.BOLD, 14));
        titleLabel.setForeground(Theme.TEXT);
        titles.add(titleLabel);
        if (subtitle != null) {
            JLabel sub = new JLabel(subtitle);
            sub.setFont(Theme.font(Font.PLAIN, 12));
            sub.setForeground(Theme.MUTED);
            titles.add(Box.createVerticalStrut(2));
            titles.add(sub);
        }
        header.add(titles, BorderLayout.CENTER);
        if (actions.length > 0) {
            header.add(row(6, actions), BorderLayout.EAST);
        }
        card.add(header, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    /** A transparent horizontal row of components separated by {@code gap} pixels. */
    public static JPanel row(int gap, JComponent... items) {
        JPanel row = new JPanel();
        row.setOpaque(false);
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        for (int i = 0; i < items.length; i++) {
            if (i > 0) {
                row.add(Box.createHorizontalStrut(gap));
            }
            items[i].setAlignmentY(Component.CENTER_ALIGNMENT);
            row.add(items[i]);
        }
        return row;
    }

    public static JTextField codeField(String text) {
        JTextField field = new JTextField(text);
        field.setFont(Theme.mono(14));
        field.setForeground(Theme.TEXT);
        field.setCaretColor(Theme.ACCENT);
        field.setBackground(Theme.SURFACE_ALT);
        field.setBorder(BorderFactory.createCompoundBorder(new RoundBorder(Theme.BORDER, 10),
                BorderFactory.createEmptyBorder(9, 12, 9, 12)));
        return field;
    }

    public static JTextArea codeArea(String text, boolean editable) {
        JTextArea area = new JTextArea(text);
        area.setFont(Theme.mono(13));
        area.setForeground(Theme.TEXT);
        area.setCaretColor(Theme.ACCENT);
        area.setBackground(Theme.SURFACE_ALT);
        area.setEditable(editable);
        area.setTabSize(4);
        area.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        return area;
    }

    public static JScrollPane scroll(JComponent content) {
        JScrollPane pane = new JScrollPane(content);
        pane.setBorder(new RoundBorder(Theme.BORDER, 10));
        pane.getViewport().setBackground(content.getBackground());
        pane.getVerticalScrollBar().setUnitIncrement(16);
        pane.getHorizontalScrollBar().setUnitIncrement(16);
        return pane;
    }

    /** A small muted label, used for hints and status lines. */
    public static JLabel hint(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.font(Font.PLAIN, 12));
        label.setForeground(Theme.MUTED);
        return label;
    }

    /** A rounded one-pixel outline that leaves the corners transparent. */
    public static final class RoundBorder extends AbstractBorder {
        private static final long serialVersionUID = 1L;
        private final Color color;
        private final int radius;

        public RoundBorder(Color color, int radius) {
            this.color = color;
            this.radius = radius;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = Theme.smooth(g.create());
            Color outside = c.getParent() == null ? Theme.BACKGROUND : c.getParent().getBackground();
            g2.setColor(outside);
            java.awt.geom.Area corners = new java.awt.geom.Area(new java.awt.Rectangle(x, y, width, height));
            corners.subtract(new java.awt.geom.Area(new java.awt.geom.RoundRectangle2D.Float(x, y, width, height, radius, radius)));
            g2.fill(corners);
            g2.setColor(color);
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(2, 2, 2, 2);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(2, 2, 2, 2);
            return insets;
        }
    }

    /** Paints buttons as flat rounded pills. */
    private static final class FlatButtonUI extends BasicButtonUI {
        private final Kind kind;

        FlatButtonUI(Kind kind) {
            this.kind = kind;
        }

        @Override
        public void paint(Graphics g, JComponent c) {
            AbstractButton b = (AbstractButton) c;
            Graphics2D g2 = Theme.smooth(g.create());
            boolean hover = b.getModel().isRollover();
            boolean pressed = b.getModel().isPressed();
            Color fill;
            Color line = null;
            switch (kind) {
                case PRIMARY -> fill = !b.isEnabled() ? new Color(0xA5B4FC) : pressed || hover ? Theme.ACCENT_DARK : Theme.ACCENT;
                case SECONDARY -> {
                    fill = pressed ? Theme.BORDER : hover ? Theme.SURFACE_ALT : Theme.SURFACE;
                    line = Theme.BORDER;
                }
                default -> fill = pressed ? Theme.BORDER : hover ? Theme.ACCENT_SOFT : new Color(0, 0, 0, 0);
            }
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 10, 10);
            if (line != null) {
                g2.setColor(line);
                g2.drawRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 10, 10);
            }
            g2.dispose();
            super.paint(g, c);
        }

        @Override
        protected void paintText(Graphics g, AbstractButton b, java.awt.Rectangle textRect, String text) {
            Graphics2D g2 = Theme.smooth(g);
            g2.setFont(b.getFont());
            g2.setColor(b.isEnabled() ? b.getForeground() : Theme.MUTED);
            g2.drawString(text, textRect.x, textRect.y + g2.getFontMetrics().getAscent());
        }

        @Override
        public Dimension getPreferredSize(JComponent c) {
            Dimension d = super.getPreferredSize(c);
            return new Dimension(d.width, Math.max(d.height, 34));
        }
    }

    /** An empty border with the same padding on all sides. */
    public static Border pad(int size) {
        return BorderFactory.createEmptyBorder(size, size, size, size);
    }
}
