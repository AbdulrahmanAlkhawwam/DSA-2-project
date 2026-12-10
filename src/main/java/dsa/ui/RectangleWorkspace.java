package dsa.ui;

import dsa.common.InputFormatException;
import dsa.rect.AsciiDrawing;
import dsa.rect.Assembler;
import dsa.rect.ExpressionRepair;
import dsa.rect.Piece;
import dsa.rect.RectExpression;
import dsa.rect.RectNode;
import dsa.rect.Rotation;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.io.IOException;
import java.awt.Window;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Question 1: a rectangle cut into named pieces, shown as an expression, a binary tree,
 * a to-scale picture and a text drawing, with conversions between them.
 */
public final class RectangleWorkspace extends JPanel {

    private static final long serialVersionUID = 1L;

    static final String SAMPLE = "(A[20,10] | (B[20,10] | C[30,10])) - (D[30,50] | (E[40,30] - F[40,20]))";

    /** Text drawings larger than this many characters are not shown; they would be too slow and unreadable. */
    private static final int MAX_DRAWING_CHARS = 250_000;

    private final JTextField expression = Widgets.codeField(SAMPLE);
    private final JButton fix = Widgets.button("Fix", Widgets.Kind.SECONDARY, Icons.Glyph.FIX);
    private final StatusLine status = new StatusLine();
    private final TreeView treeView = new TreeView();
    private final LayoutView layoutView = new LayoutView();
    private final JTextArea drawing = Widgets.codeArea("", false);
    private final Timer debounce = new Timer(300, e -> check());
    private transient RectNode tree;
    private boolean updating;

    public RectangleWorkspace() {
        super(new BorderLayout(0, 16));
        setOpaque(false);
        setBorder(Widgets.pad(20));

        add(inputCard(), BorderLayout.NORTH);
        add(results(), BorderLayout.CENTER);

        debounce.setRepeats(false);
        expression.addActionListener(e -> build());
        expression.getDocument().addDocumentListener(new DocumentListener() {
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
        treeView.setEmptyMessage("Enter an expression and press Build");
        build();
    }

    private JComponent inputCard() {
        JButton build = Widgets.button("Build", Widgets.Kind.PRIMARY, Icons.Glyph.BUILD);
        build.addActionListener(e -> build());
        build.setToolTipText("Read the expression and fix common mistakes (or press Enter)");
        JButton paste = Widgets.button("Paste", Widgets.Kind.SECONDARY, Icons.Glyph.PASTE);
        paste.setToolTipText("Replace the expression with the clipboard, fixing common mistakes");
        paste.addActionListener(e -> paste());
        fix.addActionListener(e -> applyFix());
        fix.setVisible(false);

        JPanel field = new JPanel(new BorderLayout(10, 0));
        field.setOpaque(false);
        field.add(expression, BorderLayout.CENTER);
        field.add(Widgets.row(8, fix, paste, build), BorderLayout.EAST);

        JButton openExpression = Widgets.button("Open expression…", Widgets.Kind.SECONDARY, Icons.Glyph.OPEN);
        openExpression.addActionListener(e -> openExpression());
        JButton openDrawing = Widgets.button("Open drawing…", Widgets.Kind.SECONDARY, Icons.Glyph.OPEN);
        openDrawing.addActionListener(e -> openDrawing());
        JButton assemble = Widgets.button("Assemble pieces…", Widgets.Kind.SECONDARY, Icons.Glyph.ASSEMBLE);
        assemble.setToolTipText("Check whether a set of pieces can form one rectangle");
        assemble.addActionListener(e -> assemble());
        JButton rotate = Widgets.button("Rotate 90°", Widgets.Kind.SECONDARY, Icons.Glyph.ROTATE);
        rotate.setToolTipText("Turn the whole picture a quarter turn clockwise");
        rotate.addActionListener(e -> rotate());
        JButton saveExpression = Widgets.button("Save expression…", Widgets.Kind.GHOST, Icons.Glyph.SAVE);
        saveExpression.addActionListener(e -> saveExpression());
        JButton saveDrawing = Widgets.button("Save drawing…", Widgets.Kind.GHOST, Icons.Glyph.SAVE);
        saveDrawing.addActionListener(e -> saveDrawing());

        JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false);
        actions.add(Widgets.row(8, openExpression, openDrawing, assemble, rotate), BorderLayout.WEST);
        actions.add(Widgets.row(4, saveExpression, saveDrawing), BorderLayout.EAST);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(field, BorderLayout.NORTH);
        body.add(status, BorderLayout.CENTER);
        body.add(actions, BorderLayout.SOUTH);

        return Widgets.card("Expression",
                "Pieces are written name[width,height].  |  puts two parts side by side,  -  stacks them.",
                body);
    }

    private JComponent results() {
        JButton copy = Widgets.button("Copy", Widgets.Kind.GHOST, Icons.Glyph.COPY);
        copy.addActionListener(e -> {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(drawing.getText()), null);
            status.show(StatusLine.Kind.INFO, "Text drawing copied to the clipboard.");
        });

        JPanel grid = new JPanel(new GridLayout(1, 3, 16, 0));
        grid.setOpaque(false);
        grid.add(Widgets.card("Cutting tree", "Cuts are inner nodes, pieces are leaves", treeView));
        grid.add(Widgets.card("Layout", "Pieces drawn to scale", layoutView));
        JComponent scroll = Widgets.scroll(drawing);
        scroll.setPreferredSize(new Dimension(300, 200));
        grid.add(Widgets.card("Text drawing", "One character per unit", scroll, copy));
        return grid;
    }

    private void edited() {
        if (!updating) {
            debounce.restart();
        }
    }

    /** Live check while typing: refreshes the views if the text is valid, otherwise explains the problem. */
    private void check() {
        String text = expression.getText();
        if (text.isBlank()) {
            Widgets.markField(expression, false);
            fix.setVisible(false);
            status.show(StatusLine.Kind.INFO, "Type an expression, or paste one.");
            return;
        }
        try {
            show(RectExpression.parse(text), null, false);
        } catch (InputFormatException e) {
            reportError(text, e);
        }
    }

    /** Reads the expression field, fixing common mistakes if that makes it valid, and refreshes every view. */
    public void build() {
        load(expression.getText(), null);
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
        load(text, "Pasted");
    }

    private void applyFix() {
        load(expression.getText(), null);
    }

    /** Parses {@code text}; if that fails, tries the automatic fixes before reporting the error. */
    private void load(String text, String source) {
        debounce.stop();
        try {
            show(RectExpression.parse(text), source, true);
            return;
        } catch (InputFormatException original) {
            ExpressionRepair.Result repair = ExpressionRepair.repair(text);
            try {
                RectNode node = RectExpression.parse(repair.text());
                String fixed = "Fixed: " + String.join(", ", repair.changes());
                show(node, source == null ? fixed : source + "  ·  " + fixed, true);
            } catch (InputFormatException stillBroken) {
                setText(repair.text());
                reportError(repair.text(), stillBroken);
            }
        }
    }

    private void reportError(String text, InputFormatException e) {
        Widgets.markField(expression, true);
        ExpressionRepair.Result repair = ExpressionRepair.repair(text);
        boolean fixable = false;
        if (repair.changed()) {
            try {
                RectExpression.parse(repair.text());
                fixable = true;
            } catch (InputFormatException ignored) {
                // The fixes alone are not enough; just show the error.
            }
        }
        fix.setVisible(fixable);
        fix.setToolTipText(fixable ? "Will " + String.join(", ", repair.changes()) : null);
        fix.getParent().revalidate();
        status.show(StatusLine.Kind.ERROR, e.getMessage() + (fixable ? "  Press Fix to correct it." : ""));
    }

    private void setText(String text) {
        updating = true;
        try {
            expression.setText(text);
            expression.setCaretPosition(0);
        } finally {
            updating = false;
        }
    }

    private void show(RectNode node, String source, boolean reformat) {
        tree = node;
        if (reformat) {
            setText(RectExpression.format(node));
        }
        Widgets.markField(expression, false);
        fix.setVisible(false);
        fix.getParent().revalidate();
        treeView.setDiagram(TreeDiagram.rectangles(node));
        layoutView.setTree(node);

        String problem = AsciiDrawing.problem(node);
        long chars = (long) node.width() * node.height();
        if (problem == null && chars > MAX_DRAWING_CHARS) {
            problem = "The text drawing would be " + node.width() + " × " + node.height()
                    + " characters, too large to show. Use smaller sizes to see it here.";
        }
        drawing.setText(problem == null ? AsciiDrawing.renderText(node) : problem);
        drawing.setForeground(problem == null ? Theme.TEXT : Theme.ERROR);
        drawing.setLineWrap(problem != null);
        drawing.setWrapStyleWord(true);
        drawing.setCaretPosition(0);

        List<Piece> pieces = RectExpression.pieces(node);
        String summary = node.width() + " × " + node.height() + "  ·  " + pieces.size()
                + (pieces.size() == 1 ? " piece" : " pieces") + "  ·  depth " + RectExpression.depth(node);
        String message = source == null ? summary : source + "  ·  " + summary;

        List<String> warnings = new ArrayList<>();
        String repeated = repeatedNames(pieces);
        if (repeated != null) {
            warnings.add("the name " + repeated + " is used more than once");
        }
        if (problem != null) {
            warnings.add("no text drawing (see the panel below)");
        }
        if (warnings.isEmpty()) {
            status.show(StatusLine.Kind.OK, message);
        } else {
            status.show(StatusLine.Kind.WARNING, message + "  ·  Note: " + String.join("; ", warnings) + ".");
        }
    }

    /** Names that appear on more than one piece, e.g. "A and C", or {@code null} if all are unique. */
    private static String repeatedNames(List<Piece> pieces) {
        Set<Character> seen = new HashSet<>();
        Set<Character> repeated = new LinkedHashSet<>();
        for (Piece piece : pieces) {
            if (!seen.add(piece.name())) {
                repeated.add(piece.name());
            }
        }
        if (repeated.isEmpty()) {
            return null;
        }
        return repeated.stream().map(String::valueOf).collect(Collectors.joining(", "));
    }

    private void rotate() {
        if (tree == null) {
            return;
        }
        show(Rotation.clockwise(tree), "Rotated 90° clockwise", true);
    }

    private void openExpression() {
        String text = Files.open(this, "Open expression", "expressions");
        if (text == null) {
            return;
        }
        load(text, "Opened expression");
    }

    private void openDrawing() {
        String text = Files.open(this, "Open text drawing", "drawings");
        if (text == null) {
            return;
        }
        try {
            show(AsciiDrawing.parse(text), "Read from drawing", true);
        } catch (InputFormatException e) {
            status.show(StatusLine.Kind.ERROR, "Could not read the drawing: " + e.getMessage());
        }
    }

    private void saveExpression() {
        if (tree == null) {
            return;
        }
        String name = Files.save(this, "Save expression", "expressions", "expression.txt", RectExpression.format(tree) + "\n");
        if (name != null) {
            status.show(StatusLine.Kind.INFO, "Saved the expression to " + name + ".");
        }
    }

    private void saveDrawing() {
        if (tree == null) {
            return;
        }
        String problem = AsciiDrawing.problem(tree);
        if (problem != null) {
            status.show(StatusLine.Kind.ERROR, problem);
            return;
        }
        String name = Files.save(this, "Save text drawing", "drawings", "drawing.txt", AsciiDrawing.renderText(tree));
        if (name != null) {
            status.show(StatusLine.Kind.INFO, "Saved the drawing to " + name + ".");
        }
    }

    private void assemble() {
        String start = tree == null ? "" : RectExpression.pieces(tree).stream().map(Piece::toString).collect(Collectors.joining(", "));
        AssembleDialog dialog = new AssembleDialog(SwingUtilities.getWindowAncestor(this), start);
        dialog.setVisible(true);
        dialog.result().ifPresent(node -> show(node, "Pieces assembled", true));
    }

    /** Lets the user list pieces and searches for a way to join them into one rectangle. */
    private static final class AssembleDialog extends JDialog {
        private static final long serialVersionUID = 1L;
        private transient RectNode result;

        AssembleDialog(Window owner, String pieces) {
            super(owner, "Assemble pieces", ModalityType.APPLICATION_MODAL);
            JTextArea input = Widgets.codeArea(pieces, true);
            input.setLineWrap(true);
            input.setWrapStyleWord(true);
            input.setRows(5);
            JCheckBox rotation = new JCheckBox("Pieces may be rotated");
            rotation.setOpaque(false);
            rotation.setFont(Theme.font(Font.PLAIN, 13));
            StatusLine message = new StatusLine();
            message.show(StatusLine.Kind.INFO, "Up to " + Assembler.MAX_PIECES + " pieces, e.g. A[20,10], B[20,10]");

            JButton find = Widgets.button("Find arrangement", Widgets.Kind.PRIMARY, Icons.Glyph.CHECK);
            JButton cancel = Widgets.button("Cancel", Widgets.Kind.SECONDARY);
            cancel.addActionListener(e -> dispose());
            find.addActionListener(e -> {
                try {
                    List<Piece> list = RectExpression.parsePieces(input.getText());
                    Optional<RectNode> found = Assembler.assemble(list, rotation.isSelected());
                    if (found.isPresent()) {
                        result = found.get();
                        dispose();
                    } else {
                        message.show(StatusLine.Kind.ERROR, "These pieces cannot be joined into one rectangle without gaps.");
                    }
                } catch (InputFormatException | IllegalArgumentException ex) {
                    message.show(StatusLine.Kind.ERROR, ex.getMessage());
                }
            });

            JPanel footer = new JPanel(new BorderLayout());
            footer.setOpaque(false);
            footer.add(rotation, BorderLayout.WEST);
            footer.add(Widgets.row(8, cancel, find), BorderLayout.EAST);

            JPanel body = new JPanel(new BorderLayout(0, 12));
            body.setOpaque(false);
            body.add(Widgets.scroll(input), BorderLayout.CENTER);
            body.add(message, BorderLayout.SOUTH);

            JPanel content = new JPanel(new BorderLayout(0, 14));
            content.setBackground(Theme.BACKGROUND);
            content.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
            content.add(Widgets.card("Pieces", "Can they form a single rectangle using straight cuts only?", body), BorderLayout.CENTER);
            content.add(footer, BorderLayout.SOUTH);
            setContentPane(content);
            getRootPane().setDefaultButton(find);
            setSize(560, 340);
            setLocationRelativeTo(owner);
        }

        Optional<RectNode> result() {
            return Optional.ofNullable(result);
        }
    }
}
