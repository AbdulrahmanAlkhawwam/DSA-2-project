package dsa.ui;

import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Colours, fonts and drawing settings shared by the whole interface. */
public final class Theme {

    public static final Color BACKGROUND = new Color(0xF4F6FA);
    public static final Color SURFACE = Color.WHITE;
    public static final Color SURFACE_ALT = new Color(0xF8FAFC);
    public static final Color BORDER = new Color(0xE2E8F0);
    public static final Color TEXT = new Color(0x0F172A);
    public static final Color MUTED = new Color(0x64748B);
    public static final Color ACCENT = new Color(0x4F46E5);
    public static final Color ACCENT_DARK = new Color(0x4338CA);
    public static final Color ACCENT_SOFT = new Color(0xEEF2FF);
    public static final Color SECONDARY = new Color(0xF59E0B);
    public static final Color SUCCESS = new Color(0x059669);
    public static final Color ERROR = new Color(0xDC2626);
    public static final Color ERROR_SOFT = new Color(0xFEF2F2);
    public static final Color HEADER = new Color(0x111827);

    /** Fill colours for pieces; each has a matching darker outline in {@link #PIECE_EDGES}. */
    public static final Color[] PIECES = {
            new Color(0xC7D2FE), new Color(0xBBF7D0), new Color(0xFDE68A), new Color(0xFBCFE8),
            new Color(0xBAE6FD), new Color(0xFED7AA), new Color(0xDDD6FE), new Color(0xA7F3D0),
    };
    public static final Color[] PIECE_EDGES = {
            new Color(0x4F46E5), new Color(0x16A34A), new Color(0xD97706), new Color(0xDB2777),
            new Color(0x0284C7), new Color(0xEA580C), new Color(0x7C3AED), new Color(0x059669),
    };

    public static final int RADIUS = 12;

    private static final String SANS = Font.SANS_SERIF;
    private static final String MONO = Font.MONOSPACED;

    private Theme() {
    }

    public static Font font(int style, float size) {
        return new Font(SANS, style, Math.round(size));
    }

    public static Font mono(float size) {
        return new Font(MONO, Font.PLAIN, Math.round(size));
    }

    public static Color pieceFill(int index) {
        return PIECES[Math.floorMod(index, PIECES.length)];
    }

    public static Color pieceEdge(int index) {
        return PIECE_EDGES[Math.floorMod(index, PIECE_EDGES.length)];
    }

    /** Turns on anti-aliasing for shapes and text. */
    public static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        return g2;
    }

    /** Applies the theme's fonts and colours to standard Swing components. */
    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ignored) {
            // The default look and feel is fine as a fallback.
        }
        FontUIResource base = new FontUIResource(font(Font.PLAIN, 13));
        for (Object key : UIManager.getLookAndFeelDefaults().keySet().toArray()) {
            if (key.toString().endsWith(".font")) {
                UIManager.put(key, base);
            }
        }
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("OptionPane.background", SURFACE);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("CheckBox.background", SURFACE);
        UIManager.put("TextField.selectionBackground", ACCENT_SOFT);
        UIManager.put("TextArea.selectionBackground", ACCENT_SOFT);
        UIManager.put("TextField.selectionForeground", TEXT);
        UIManager.put("TextArea.selectionForeground", TEXT);
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ToolTip.background", HEADER);
        UIManager.put("ToolTip.foreground", Color.WHITE);
        UIManager.put("ToolTip.border", javax.swing.BorderFactory.createEmptyBorder(4, 8, 4, 8));
    }
}
