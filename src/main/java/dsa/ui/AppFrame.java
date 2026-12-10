package dsa.ui;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/** The main window: a header with the two workspaces as tabs. */
public final class AppFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    public static final String RECTANGLES = "rectangles";
    public static final String TREES = "trees";

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final transient List<Tab> tabs = new ArrayList<>();

    public AppFrame() {
        super("Tree Lab · DSA 2");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 700));
        setSize(new Dimension(1380, 840));
        setLocationRelativeTo(null);

        content.setBackground(Theme.BACKGROUND);
        content.add(new RectangleWorkspace(), RECTANGLES);
        content.add(new TreeWorkspace(), TREES);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BACKGROUND);
        root.add(header(), BorderLayout.NORTH);
        root.add(content, BorderLayout.CENTER);
        setContentPane(root);
        showTab(RECTANGLES);
    }

    /** Switches to {@link #RECTANGLES} or {@link #TREES}. */
    public void showTab(String id) {
        cards.show(content, id);
        for (Tab tab : tabs) {
            tab.setSelected(tab.id.equals(id));
        }
    }

    private JComponent header() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.HEADER);
        header.setBorder(BorderFactory.createEmptyBorder(14, 22, 14, 22));

        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.X_AXIS));
        brand.add(new Logo());
        brand.add(Box.createHorizontalStrut(12));
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Tree Lab");
        title.setFont(Theme.font(Font.BOLD, 17));
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Data Structures & Algorithms 2 — tree conversions");
        subtitle.setFont(Theme.font(Font.PLAIN, 12));
        subtitle.setForeground(new Color(0x94A3B8));
        titles.add(title);
        titles.add(subtitle);
        brand.add(titles);
        header.add(brand, BorderLayout.WEST);

        JPanel switcher = new JPanel();
        switcher.setOpaque(false);
        switcher.setLayout(new BoxLayout(switcher, BoxLayout.X_AXIS));
        switcher.add(tab(RECTANGLES, "1 · Rectangle cutting"));
        switcher.add(Box.createHorizontalStrut(6));
        switcher.add(tab(TREES, "2 · General ↔ binary tree"));
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(switcher, BorderLayout.CENTER);
        header.add(wrap, BorderLayout.EAST);
        return header;
    }

    private Tab tab(String id, String text) {
        Tab tab = new Tab(id, text);
        tab.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                showTab(id);
            }
        });
        tabs.add(tab);
        return tab;
    }

    /** A pill-shaped tab in the header. */
    private static final class Tab extends JLabel {
        private static final long serialVersionUID = 1L;
        private final String id;
        private boolean selected;

        Tab(String id, String text) {
            super(text);
            this.id = id;
            setFont(Theme.font(Font.BOLD, 13));
            setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setSelected(false);
        }

        void setSelected(boolean selected) {
            this.selected = selected;
            setForeground(selected ? Theme.HEADER : new Color(0xCBD5E1));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (selected) {
                Graphics2D g2 = Theme.smooth(g.create());
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }

    /** A small mark: three nodes of a tree. */
    private static final class Logo extends JComponent {
        private static final long serialVersionUID = 1L;

        Logo() {
            Dimension size = new Dimension(34, 34);
            setPreferredSize(size);
            setMaximumSize(size);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g.create());
            g2.setColor(Theme.ACCENT);
            g2.fillRoundRect(0, 0, 34, 34, 10, 10);
            g2.setColor(Color.WHITE);
            g2.setStroke(new java.awt.BasicStroke(2f));
            g2.drawLine(17, 11, 10, 23);
            g2.drawLine(17, 11, 24, 23);
            g2.fillOval(13, 7, 8, 8);
            g2.fillOval(6, 20, 8, 8);
            g2.fillOval(20, 20, 8, 8);
            g2.dispose();
        }
    }
}
