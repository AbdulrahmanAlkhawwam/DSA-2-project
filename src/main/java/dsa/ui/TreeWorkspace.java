package dsa.ui;

import dsa.common.InputFormatException;
import dsa.trees.BinaryNode;
import dsa.trees.GeneralNode;
import dsa.trees.GeneralTreeFormat;
import dsa.trees.GeneralTreeRepair;
import dsa.trees.TreeConverter;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.io.IOException;

/**
 * Question 2: a general tree typed as {@code parent->children} lines, shown next to its
 * left-child, right-sibling binary tree. Every edit is converted both ways and checked.
 */
public final class TreeWorkspace extends JPanel {

    private static final long serialVersionUID = 1L;

    static final String SAMPLE = "A->B,C,D\nB->E,F\nC->G\nD->H,I,J\nJ->K\n";

    private final JTextArea editor = Widgets.codeArea(SAMPLE, true);
    private final StatusLine status = new StatusLine();
    private final StatusLine roundTrip = new StatusLine();
    private final TreeView generalView = new TreeView();
    private final TreeView binaryView = new TreeView();
    private final Timer debounce = new Timer(250, e -> refresh(null));
    private final JButton fix = Widgets.button("Fix", Widgets.Kind.SECONDARY, Icons.Glyph.FIX);
    private JComponent editorScroll;
    private boolean updating;

    public TreeWorkspace() {
        super(new BorderLayout(16, 0));
        setOpaque(false);
        setBorder(Widgets.pad(20));
        debounce.setRepeats(false);

        add(editorCard(), BorderLayout.WEST);
        add(views(), BorderLayout.CENTER);

        editor.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                edited();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                edited();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                edited();
            }
        });
        refresh(null);
    }

    private JComponent editorCard() {
        JButton open = Widgets.button("Open…", Widgets.Kind.SECONDARY, Icons.Glyph.OPEN);
        open.addActionListener(e -> {
            String text = Files.open(this, "Open tree", "trees");
            if (text != null) {
                setText(text);
                refresh("Opened");
            }
        });
        JButton save = Widgets.button("Save…", Widgets.Kind.SECONDARY, Icons.Glyph.SAVE);
        save.addActionListener(e -> save());
        JButton sample = Widgets.button("Sample", Widgets.Kind.GHOST, Icons.Glyph.RESET);
        sample.addActionListener(e -> {
            setText(SAMPLE);
            refresh(null);
        });
        JButton paste = Widgets.button("Paste", Widgets.Kind.SECONDARY, Icons.Glyph.PASTE);
        paste.setToolTipText("Replace the tree with the clipboard, fixing common mistakes");
        paste.addActionListener(e -> paste());
        fix.addActionListener(e -> applyFix());
        fix.setVisible(false);

        JComponent scroll = Widgets.scroll(editor);
        scroll.setPreferredSize(new Dimension(260, 300));
        editorScroll = scroll;

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(0, 10));
        footer.setOpaque(false);
        footer.add(Widgets.hint("<html>One parent per line, children in order:<br><code>A-&gt;B,C,D</code></html>"), BorderLayout.NORTH);
        footer.add(Widgets.row(8, open, save, sample), BorderLayout.SOUTH);
        body.add(footer, BorderLayout.SOUTH);

        JPanel card = Widgets.card("Definition", "Updates as you type", body, fix, paste);
        card.setPreferredSize(new Dimension(340, 400));
        return card;
    }

    private JComponent views() {
        generalView.setEmptyMessage("Fix the tree definition to see it here");
        binaryView.setEmptyMessage("The binary tree appears once the general tree is valid");

        JPanel grid = new JPanel(new GridLayout(1, 2, 16, 0));
        grid.setOpaque(false);
        grid.add(Widgets.card("General tree", "Any number of children per node", generalView));
        grid.add(Widgets.card("Binary tree", "Left-child, right-sibling form", binaryView));

        JPanel statusRow = new JPanel(new GridLayout(2, 1, 0, 6));
        statusRow.setOpaque(false);
        statusRow.add(status);
        statusRow.add(roundTrip);

        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);
        panel.add(grid, BorderLayout.CENTER);
        panel.add(statusRow, BorderLayout.SOUTH);
        return panel;
    }

    private void edited() {
        if (!updating) {
            debounce.restart();
        }
    }

    private void setText(String text) {
        updating = true;
        try {
            editor.setText(text);
            editor.setCaretPosition(0);
        } finally {
            updating = false;
        }
    }

    private void paste() {
        String text;
        try {
            text = (String) Toolkit.getDefaultToolkit().getSystemClipboard().getData(DataFlavor.stringFlavor);
        } catch (UnsupportedFlavorException | IOException | IllegalStateException e) {
            status.show(StatusLine.Kind.ERROR, "The clipboard does not contain text.");
            return;
        }
        if (text == null || text.isBlank()) {
            status.show(StatusLine.Kind.ERROR, "The clipboard is empty.");
            return;
        }
        GeneralTreeRepair.Result repair = GeneralTreeRepair.repair(text);
        setText(repair.changed() ? repair.text() : text);
        refresh(repair.changed() ? "Pasted  ·  Fixed: " + String.join(", ", repair.changes()) : "Pasted");
    }

    private void applyFix() {
        GeneralTreeRepair.Result repair = GeneralTreeRepair.repair(editor.getText());
        setText(repair.text());
        refresh(repair.changed() ? "Fixed: " + String.join(", ", repair.changes()) : null);
    }

    /** Re-reads the editor; {@code note} (may be null) is shown before the summary. */
    private void refresh(String note) {
        debounce.stop();
        GeneralNode general;
        try {
            general = GeneralTreeFormat.parse(editor.getText());
        } catch (InputFormatException e) {
            Widgets.markScroll(editorScroll, true);
            boolean fixable = isFixable(editor.getText());
            fix.setVisible(fixable);
            fix.setToolTipText(fixable ? "Will " + String.join(", ", GeneralTreeRepair.repair(editor.getText()).changes()) : null);
            fix.getParent().revalidate();
            String message = e.getMessage() + (fixable ? "  Press Fix to correct it." : "");
            status.show(StatusLine.Kind.ERROR, note == null ? message : note + "  ·  " + message);
            roundTrip.show(StatusLine.Kind.INFO, "");
            generalView.setDiagram(null);
            binaryView.setDiagram(null);
            return;
        }
        Widgets.markScroll(editorScroll, false);
        fix.setVisible(false);
        fix.getParent().revalidate();
        BinaryNode binary = TreeConverter.toBinary(general);
        GeneralNode back = TreeConverter.toGeneral(binary);

        generalView.setDiagram(TreeDiagram.general(general));
        binaryView.setDiagram(TreeDiagram.leftChildRightSibling(binary));
        String summary = general.size() + " nodes  ·  general tree height " + general.height()
                + "  ·  binary tree height " + binary.height();
        status.show(StatusLine.Kind.OK, note == null ? summary : note + "  ·  " + summary);
        if (back.equals(general)) {
            roundTrip.show(StatusLine.Kind.OK, "Converting the binary tree back gives the same general tree.");
        } else {
            roundTrip.show(StatusLine.Kind.ERROR, "Converting back gave a different tree.");
        }
    }

    private static boolean isFixable(String text) {
        GeneralTreeRepair.Result repair = GeneralTreeRepair.repair(text);
        if (!repair.changed()) {
            return false;
        }
        try {
            GeneralTreeFormat.parse(repair.text());
            return true;
        } catch (InputFormatException e) {
            return false;
        }
    }

    private void save() {
        try {
            GeneralNode general = GeneralTreeFormat.parse(editor.getText());
            String name = Files.save(this, "Save tree", "trees", "tree.txt", GeneralTreeFormat.format(general));
            if (name != null) {
                status.show(StatusLine.Kind.INFO, "Saved the tree to " + name + ".");
            }
        } catch (InputFormatException e) {
            status.show(StatusLine.Kind.ERROR, "Fix the tree before saving: " + e.getMessage());
        }
    }
}
