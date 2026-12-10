package dsa.ui;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Stroke;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;

/** Paints a {@link TreeDiagram}, scaled down if needed so that the whole tree is visible. */
public final class TreeView extends JComponent {

    private static final long serialVersionUID = 1L;

    private static final int MARGIN = 24;
    private static final int LEVEL_GAP = 78;
    private static final int CIRCLE = 36;
    private static final int PIECE_W = 62;
    private static final int PIECE_H = 42;
    private static final double MAX_ZOOM = 1.3;

    private transient TreeDiagram diagram;
    private String emptyMessage = "Nothing to show yet";

    public TreeView() {
        setOpaque(true);
        setBackground(Theme.SURFACE);
        setPreferredSize(new Dimension(360, 280));
        setMinimumSize(new Dimension(120, 120));
    }

    public void setDiagram(TreeDiagram diagram) {
        this.diagram = diagram;
        repaint();
    }

    public void setEmptyMessage(String message) {
        this.emptyMessage = message;
        repaint();
    }

    private int columnWidth() {
        boolean pieces = diagram.nodes().stream().anyMatch(n -> n.style() == TreeDiagram.NodeStyle.PIECE);
        return pieces ? PIECE_W + 14 : CIRCLE + 22;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g.create());
        g2.setColor(getBackground());
        g2.fillRect(0, 0, getWidth(), getHeight());

        if (diagram == null || diagram.nodes().isEmpty()) {
            paintEmpty(g2);
            g2.dispose();
            return;
        }

        int legendHeight = diagram.hasStyledEdges() ? 26 : 0;
        if (legendHeight > 0) {
            paintLegend(g2);
        }

        int column = columnWidth();
        double naturalWidth = diagram.columns() * column;
        double naturalHeight = (diagram.levels() - 1) * LEVEL_GAP + PIECE_H;
        double availableWidth = getWidth() - 2.0 * MARGIN;
        double availableHeight = getHeight() - 2.0 * MARGIN - legendHeight;
        double zoom = Math.min(MAX_ZOOM, Math.min(availableWidth / naturalWidth, availableHeight / naturalHeight));
        zoom = Math.max(zoom, 0.05);

        double offsetX = (getWidth() - naturalWidth * zoom) / 2;
        double offsetY = MARGIN + legendHeight + Math.max(0, (availableHeight - naturalHeight * zoom) / 2);
        g2.translate(offsetX, offsetY);
        g2.scale(zoom, zoom);

        for (TreeDiagram.Edge edge : diagram.edges()) {
            paintEdge(g2, edge, column);
        }
        for (TreeDiagram.Node node : diagram.nodes()) {
            paintNode(g2, node, center(node, column));
        }
        g2.dispose();
    }

    private Point2D center(TreeDiagram.Node node, int column) {
        return new Point2D.Double(node.x() * column + column / 2.0, node.depth() * LEVEL_GAP + PIECE_H / 2.0);
    }

    private double halfHeight(TreeDiagram.Node node) {
        return node.style() == TreeDiagram.NodeStyle.PIECE ? PIECE_H / 2.0 : CIRCLE / 2.0;
    }

    private void paintEdge(Graphics2D g2, TreeDiagram.Edge edge, int column) {
        TreeDiagram.Node from = diagram.nodes().get(edge.from());
        TreeDiagram.Node to = diagram.nodes().get(edge.to());
        Point2D a = center(from, column);
        Point2D b = center(to, column);
        Stroke old = g2.getStroke();
        switch (edge.style()) {
            case FIRST_CHILD -> {
                g2.setColor(Theme.ACCENT);
                g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            }
            case NEXT_SIBLING -> {
                g2.setColor(Theme.SECONDARY);
                g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{6f, 5f}, 0f));
            }
            default -> {
                g2.setColor(new Color(0xCBD5E1));
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            }
        }
        g2.draw(new Line2D.Double(a.getX(), a.getY() + halfHeight(from), b.getX(), b.getY() - halfHeight(to)));
        g2.setStroke(old);
    }

    private void paintNode(Graphics2D g2, TreeDiagram.Node node, Point2D c) {
        double x = c.getX();
        double y = c.getY();
        switch (node.style()) {
            case PIECE -> {
                RoundRectangle2D box = new RoundRectangle2D.Double(x - PIECE_W / 2.0, y - PIECE_H / 2.0, PIECE_W, PIECE_H, 12, 12);
                g2.setColor(Theme.pieceFill(node.colorIndex()));
                g2.fill(box);
                g2.setColor(Theme.pieceEdge(node.colorIndex()));
                g2.setStroke(new BasicStroke(1.6f));
                g2.draw(box);
                g2.setColor(Theme.TEXT);
                drawCentered(g2, node.label(), Theme.font(Font.BOLD, 15), x, y - 6);
                g2.setColor(Theme.MUTED);
                drawCentered(g2, node.detail(), Theme.font(Font.PLAIN, 11), x, y + 11);
            }
            case OPERATOR -> {
                double r = CIRCLE / 2.0;
                g2.setColor(Theme.HEADER);
                g2.fill(new java.awt.geom.Ellipse2D.Double(x - r, y - r, CIRCLE, CIRCLE));
                g2.setColor(Color.WHITE);
                drawCentered(g2, node.label(), Theme.mono(18).deriveFont(Font.BOLD), x, y);
            }
            default -> {
                double r = CIRCLE / 2.0;
                Color edge = node.colorIndex() == 1 ? Theme.SECONDARY : Theme.ACCENT;
                Color fill = node.colorIndex() == 1 ? new Color(0xFFFBEB) : Theme.ACCENT_SOFT;
                java.awt.geom.Ellipse2D circle = new java.awt.geom.Ellipse2D.Double(x - r, y - r, CIRCLE, CIRCLE);
                g2.setColor(fill);
                g2.fill(circle);
                g2.setColor(edge);
                g2.setStroke(new BasicStroke(2f));
                g2.draw(circle);
                g2.setColor(Theme.TEXT);
                drawCentered(g2, node.label(), Theme.font(Font.BOLD, node.label().length() > 2 ? 11 : 14), x, y);
            }
        }
    }

    private static void drawCentered(Graphics2D g2, String text, Font font, double cx, double cy) {
        g2.setFont(font);
        FontMetrics fm = g2.getFontMetrics();
        float x = (float) (cx - fm.stringWidth(text) / 2.0);
        float y = (float) (cy + (fm.getAscent() - fm.getDescent()) / 2.0);
        g2.drawString(text, x, y);
    }

    private void paintLegend(Graphics2D g2) {
        int x = MARGIN;
        int y = MARGIN - 6;
        g2.setFont(Theme.font(Font.PLAIN, 12));
        x = legendItem(g2, x, y, Theme.ACCENT, false, "left = first child");
        legendItem(g2, x + 18, y, Theme.SECONDARY, true, "right = next sibling");
    }

    private int legendItem(Graphics2D g2, int x, int y, Color color, boolean dashed, String text) {
        Stroke old = g2.getStroke();
        g2.setColor(color);
        g2.setStroke(dashed
                ? new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{5f, 4f}, 0f)
                : new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(x, y + 6, x + 22, y + 6);
        g2.setStroke(old);
        g2.setColor(Theme.MUTED);
        g2.drawString(text, x + 30, y + 10);
        return x + 30 + g2.getFontMetrics().stringWidth(text);
    }

    private void paintEmpty(Graphics2D g2) {
        g2.setColor(Theme.MUTED);
        drawCentered(g2, emptyMessage, Theme.font(Font.PLAIN, 13), getWidth() / 2.0, getHeight() / 2.0);
    }
}
