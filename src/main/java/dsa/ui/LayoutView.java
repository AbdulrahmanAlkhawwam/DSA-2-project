package dsa.ui;

import dsa.rect.Layout;
import dsa.rect.RectNode;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.util.List;

/** Draws the pieces of a rectangle tree to scale, each in its own colour. */
public final class LayoutView extends JComponent {

    private static final long serialVersionUID = 1L;
    private static final int MARGIN = 28;

    private transient RectNode root;
    private transient List<Layout.Placement> placements = List.of();

    public LayoutView() {
        setOpaque(true);
        setBackground(Theme.SURFACE);
        setPreferredSize(new Dimension(360, 280));
        setMinimumSize(new Dimension(120, 120));
    }

    public void setTree(RectNode root) {
        this.root = root;
        this.placements = root == null ? List.of() : Layout.of(root);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g.create());
        g2.setColor(getBackground());
        g2.fillRect(0, 0, getWidth(), getHeight());
        if (root == null) {
            g2.dispose();
            return;
        }

        int totalWidth = root.width();
        int totalHeight = root.height();
        double scale = Math.min((getWidth() - 2.0 * MARGIN) / totalWidth, (getHeight() - 2.0 * MARGIN - 18) / totalHeight);
        double drawnWidth = totalWidth * scale;
        double drawnHeight = totalHeight * scale;
        double left = (getWidth() - drawnWidth) / 2;
        double top = (getHeight() - 18 - drawnHeight) / 2;

        for (int i = 0; i < placements.size(); i++) {
            Layout.Placement p = placements.get(i);
            Rectangle2D.Double r = new Rectangle2D.Double(left + p.x() * scale, top + p.y() * scale, p.width() * scale, p.height() * scale);
            g2.setColor(Theme.pieceFill(i));
            g2.fill(r);
            g2.setColor(Theme.pieceEdge(i));
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(new Rectangle2D.Double(r.x + 0.75, r.y + 0.75, r.width - 1.5, r.height - 1.5));
            paintLabel(g2, p, r);
        }

        g2.setColor(Theme.TEXT);
        g2.setStroke(new BasicStroke(2f));
        g2.draw(new Rectangle2D.Double(left, top, drawnWidth, drawnHeight));

        g2.setFont(Theme.font(Font.PLAIN, 12));
        g2.setColor(Theme.MUTED);
        String size = totalWidth + " × " + totalHeight;
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(size, (float) (left + drawnWidth / 2 - fm.stringWidth(size) / 2.0), (float) (top + drawnHeight + 18));
        g2.dispose();
    }

    private void paintLabel(Graphics2D g2, Layout.Placement p, Rectangle2D.Double r) {
        String name = String.valueOf(p.piece().name());
        String size = p.width() + " × " + p.height();
        float nameSize = (float) Math.max(10, Math.min(26, Math.min(r.width, r.height) * 0.35));
        Font nameFont = Theme.font(Font.BOLD, nameSize);
        Font sizeFont = Theme.font(Font.PLAIN, 11);
        g2.setFont(nameFont);
        FontMetrics nameMetrics = g2.getFontMetrics();
        FontMetrics sizeMetrics = g2.getFontMetrics(sizeFont);
        boolean showSize = r.height > nameMetrics.getHeight() + sizeMetrics.getHeight() + 6
                && r.width > sizeMetrics.stringWidth(size) + 8;
        double cx = r.getCenterX();
        double cy = r.getCenterY() - (showSize ? sizeMetrics.getHeight() / 2.0 : 0);
        if (r.width > nameMetrics.stringWidth(name) + 4 && r.height > nameMetrics.getAscent()) {
            g2.setColor(Theme.TEXT);
            g2.drawString(name, (float) (cx - nameMetrics.stringWidth(name) / 2.0),
                    (float) (cy + (nameMetrics.getAscent() - nameMetrics.getDescent()) / 2.0));
        }
        if (showSize) {
            g2.setFont(sizeFont);
            g2.setColor(Theme.MUTED);
            g2.drawString(size, (float) (cx - sizeMetrics.stringWidth(size) / 2.0),
                    (float) (cy + nameMetrics.getAscent() / 2.0 + sizeMetrics.getHeight()));
        }
    }
}
