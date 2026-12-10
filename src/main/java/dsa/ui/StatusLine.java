package dsa.ui;

import javax.swing.JLabel;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;

/** A one-line message with a coloured dot showing whether the last action worked. */
final class StatusLine extends JLabel {

    private static final long serialVersionUID = 1L;

    enum Kind { OK, WARNING, ERROR, INFO }

    private Kind kind = Kind.INFO;

    StatusLine() {
        setFont(Theme.font(Font.PLAIN, 12));
        setForeground(Theme.MUTED);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 0));
    }

    void show(Kind kind, String text) {
        this.kind = kind;
        setText(text);
        setForeground(switch (kind) {
            case ERROR -> Theme.ERROR;
            case WARNING -> new java.awt.Color(0xB45309);
            case OK -> Theme.TEXT;
            case INFO -> Theme.MUTED;
        });
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getText() == null || getText().isEmpty()) {
            return;
        }
        Graphics2D g2 = Theme.smooth(g.create());
        Color dot = switch (kind) {
            case ERROR -> Theme.ERROR;
            case WARNING -> Theme.SECONDARY;
            case OK -> Theme.SUCCESS;
            case INFO -> Theme.MUTED;
        };
        g2.setColor(dot);
        int size = 8;
        g2.fillOval(2, (getHeight() - size) / 2, size, size);
        g2.dispose();
    }
}
