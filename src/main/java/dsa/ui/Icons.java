package dsa.ui;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Small line icons drawn with Java2D, so they stay sharp at any scale and need no image files.
 * Each icon is drawn on a 16 &times; 16 grid.
 */
public final class Icons {

    public enum Glyph { OPEN, SAVE, PASTE, COPY, ROTATE, BUILD, FIX, ASSEMBLE, RESET, CHECK }

    private static final int SIZE = 16;

    private Icons() {
    }

    public static Icon of(Glyph glyph, Color color) {
        return new LineIcon(glyph, color);
    }

    private record LineIcon(Glyph glyph, Color color) implements Icon {

        @Override
        public int getIconWidth() {
            return SIZE;
        }

        @Override
        public int getIconHeight() {
            return SIZE;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = Theme.smooth(g.create());
            g2.translate(x, y);
            g2.setColor(c != null && !c.isEnabled() ? Theme.MUTED : color);
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            draw(g2);
            g2.dispose();
        }

        private void draw(Graphics2D g) {
            switch (glyph) {
                case OPEN -> {
                    Path2D folder = new Path2D.Double();
                    folder.moveTo(1.5, 4);
                    folder.lineTo(1.5, 13);
                    folder.lineTo(14.5, 13);
                    folder.lineTo(14.5, 5.5);
                    folder.lineTo(8, 5.5);
                    folder.lineTo(6.5, 3);
                    folder.lineTo(2.5, 3);
                    folder.closePath();
                    g.draw(folder);
                }
                case SAVE -> {
                    Path2D disk = new Path2D.Double();
                    disk.moveTo(2, 2);
                    disk.lineTo(11.5, 2);
                    disk.lineTo(14, 4.5);
                    disk.lineTo(14, 14);
                    disk.lineTo(2, 14);
                    disk.closePath();
                    g.draw(disk);
                    g.draw(new RoundRectangle2D.Double(5, 2, 5.5, 3.5, 1, 1));
                    g.draw(new RoundRectangle2D.Double(4.5, 9, 7, 5, 1, 1));
                }
                case PASTE -> {
                    g.draw(new RoundRectangle2D.Double(2.5, 3, 11, 12, 2, 2));
                    g.draw(new RoundRectangle2D.Double(5.5, 1.5, 5, 3, 1.5, 1.5));
                    g.draw(new Line2D.Double(5.5, 8.5, 10.5, 8.5));
                    g.draw(new Line2D.Double(5.5, 11.5, 9, 11.5));
                }
                case COPY -> {
                    g.draw(new RoundRectangle2D.Double(5.5, 5.5, 9, 9, 2, 2));
                    Path2D back = new Path2D.Double();
                    back.moveTo(3.5, 10.5);
                    back.lineTo(1.5, 10.5);
                    back.lineTo(1.5, 1.5);
                    back.lineTo(10.5, 1.5);
                    back.lineTo(10.5, 3.5);
                    g.draw(back);
                }
                case ROTATE -> {
                    g.draw(new Arc2D.Double(2.5, 2.5, 11, 11, 60, 280, Arc2D.OPEN));
                    arrowHead(g, 12.2, 3.2, 0.9);
                }
                case RESET -> {
                    g.draw(new Arc2D.Double(2.5, 2.5, 11, 11, 120, -280, Arc2D.OPEN));
                    arrowHead(g, 3.8, 3.2, -0.9);
                }
                case BUILD -> {
                    Path2D play = new Path2D.Double();
                    play.moveTo(4.5, 2.5);
                    play.lineTo(13, 8);
                    play.lineTo(4.5, 13.5);
                    play.closePath();
                    g.fill(play);
                    g.draw(play);
                }
                case FIX -> {
                    g.draw(new Line2D.Double(2, 14, 10, 6));
                    g.draw(new Line2D.Double(9, 5, 11, 7));
                    sparkle(g, 12.5, 3.5, 2.2);
                    sparkle(g, 5.5, 3, 1.5);
                    sparkle(g, 13, 10, 1.5);
                }
                case ASSEMBLE -> {
                    g.draw(new RoundRectangle2D.Double(1.5, 1.5, 6, 6, 1.5, 1.5));
                    g.draw(new RoundRectangle2D.Double(8.5, 1.5, 6, 6, 1.5, 1.5));
                    g.draw(new RoundRectangle2D.Double(1.5, 8.5, 13, 6, 1.5, 1.5));
                }
                case CHECK -> {
                    Path2D tick = new Path2D.Double();
                    tick.moveTo(2.5, 8.5);
                    tick.lineTo(6.5, 12.5);
                    tick.lineTo(13.5, 3.5);
                    g.draw(tick);
                }
            }
        }

        /** A small open arrow head at (x, y); {@code dir} flips it horizontally. */
        private static void arrowHead(Graphics2D g, double x, double y, double dir) {
            Path2D head = new Path2D.Double();
            head.moveTo(x - 3.2 * dir, y - 0.6);
            head.lineTo(x, y);
            head.lineTo(x + 0.2 * dir, y + 3.4);
            g.draw(head);
        }

        private static void sparkle(Graphics2D g, double cx, double cy, double r) {
            g.draw(new Line2D.Double(cx - r, cy, cx + r, cy));
            g.draw(new Line2D.Double(cx, cy - r, cx, cy + r));
        }
    }
}
