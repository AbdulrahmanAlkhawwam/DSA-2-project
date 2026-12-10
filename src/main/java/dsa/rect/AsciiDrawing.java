package dsa.rect;

import dsa.common.InputFormatException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Converts between rectangle trees and text drawings made of {@code -} and {@code |}.
 *
 * <p>One character is one unit, so a tree of size 70 &times; 60 becomes 60 lines of 70
 * characters. Each piece draws its top border with {@code -}, its left border with {@code |}
 * and its name just inside its top-left corner; the right and bottom edges of the whole
 * drawing close it off.
 * <pre>
 * ----------
 * |A   |B  |
 * |    |   |
 * ----------
 * </pre>
 */
public final class AsciiDrawing {

    /** Smallest width and height a piece needs so that its borders and name fit. */
    public static final int MIN_SIZE = 3;

    private AsciiDrawing() {
    }

    /** Returns an error message if the tree cannot be drawn, or {@code null} if it can. */
    public static String problem(RectNode root) {
        for (Layout.Placement p : Layout.of(root)) {
            if (p.width() < MIN_SIZE || p.height() < MIN_SIZE) {
                return "Piece " + p.piece().name() + " is " + p.width() + " x " + p.height()
                        + ", too small to draw as text (each side needs at least " + MIN_SIZE + ").";
            }
        }
        return null;
    }

    /** Draws a tree. Throws {@link IllegalArgumentException} if {@link #problem} reports one. */
    public static List<String> render(RectNode root) {
        String problem = problem(root);
        if (problem != null) {
            throw new IllegalArgumentException(problem);
        }
        int width = root.width();
        int height = root.height();
        char[][] canvas = new char[height][width];
        for (char[] row : canvas) {
            Arrays.fill(row, ' ');
        }
        for (int row = 0; row < height; row++) {
            canvas[row][width - 1] = '|';
        }
        for (Layout.Placement p : Layout.of(root)) {
            for (int col = p.x(); col < p.x() + p.width(); col++) {
                canvas[p.y()][col] = '-';
            }
            for (int row = p.y() + 1; row < p.y() + p.height(); row++) {
                canvas[row][p.x()] = '|';
            }
            canvas[p.y() + 1][p.x() + 1] = p.piece().name();
        }
        Arrays.fill(canvas[height - 1], '-');

        List<String> lines = new ArrayList<>(height);
        for (char[] row : canvas) {
            lines.add(new String(row));
        }
        return lines;
    }

    /** Same as {@link #render} but joined with new lines. */
    public static String renderText(RectNode root) {
        return String.join("\n", render(root)) + "\n";
    }

    /** Reads a drawing back into a tree. */
    public static RectNode parse(String text) throws InputFormatException {
        List<String> lines = new ArrayList<>(Arrays.asList((text == null ? "" : text).replace("\r", "").split("\n", -1)));
        while (!lines.isEmpty() && lines.get(lines.size() - 1).isBlank()) {
            lines.remove(lines.size() - 1);
        }
        while (!lines.isEmpty() && lines.get(0).isBlank()) {
            lines.remove(0);
        }
        if (lines.size() < MIN_SIZE) {
            throw new InputFormatException("A drawing needs at least " + MIN_SIZE + " lines.");
        }
        int width = 0;
        for (String line : lines) {
            width = Math.max(width, stripTrailing(line).length());
        }
        if (width < MIN_SIZE) {
            throw new InputFormatException("A drawing needs to be at least " + MIN_SIZE + " characters wide.");
        }
        char[][] grid = new char[lines.size()][width];
        for (int row = 0; row < grid.length; row++) {
            Arrays.fill(grid[row], ' ');
            String line = stripTrailing(lines.get(row)).replace('\t', ' ');
            line.getChars(0, line.length(), grid[row], 0);
        }
        return new Reader(grid).read();
    }

    private static String stripTrailing(String line) {
        return line.stripTrailing();
    }

    private static boolean isLine(char c) {
        return c == '-' || c == '|';
    }

    /** Splits the drawing recursively along borders that cross a whole region. */
    private static final class Reader {
        private final char[][] grid;
        private final int width;
        private final int height;

        Reader(char[][] grid) {
            this.grid = grid;
            this.height = grid.length;
            this.width = grid[0].length;
        }

        RectNode read() throws InputFormatException {
            for (int col = 0; col < width; col++) {
                if (!isLine(grid[0][col]) || !isLine(grid[height - 1][col])) {
                    throw new InputFormatException("The first and last lines of a drawing must be borders made of '-'"
                            + " (problem at line " + (isLine(grid[0][col]) ? height : 1) + ", column " + (col + 1) + ").");
                }
            }
            for (int row = 0; row < height; row++) {
                if (!isLine(grid[row][0]) || !isLine(grid[row][width - 1])) {
                    throw new InputFormatException("Every line must start and end with a border character"
                            + " (problem at line " + (row + 1) + "). Check that all lines have the same length.");
                }
            }
            return region(0, 0, width, height);
        }

        /** Region covering columns [x0, x1) and rows [y0, y1). */
        private RectNode region(int x0, int y0, int x1, int y1) throws InputFormatException {
            int right = x1 == width ? width - 1 : x1;
            int bottom = y1 == height ? height - 1 : y1;

            for (int row = y0 + 1; row < bottom; row++) {
                if (spansRow(row, x0, right)) {
                    return new Cut(CutType.STACKED, region(x0, y0, x1, row), region(x0, row, x1, y1));
                }
            }
            for (int col = x0 + 1; col < right; col++) {
                if (spansColumn(col, y0, bottom)) {
                    return new Cut(CutType.SIDE_BY_SIDE, region(x0, y0, col, y1), region(col, y0, x1, y1));
                }
            }
            return new Piece(nameIn(x0, y0, right, bottom), x1 - x0, y1 - y0);
        }

        private boolean spansRow(int row, int left, int right) {
            for (int col = left + 1; col < right; col++) {
                if (!isLine(grid[row][col])) {
                    return false;
                }
            }
            return true;
        }

        private boolean spansColumn(int col, int top, int bottom) {
            for (int row = top + 1; row < bottom; row++) {
                if (!isLine(grid[row][col])) {
                    return false;
                }
            }
            return true;
        }

        private char nameIn(int left, int top, int right, int bottom) throws InputFormatException {
            char name = 0;
            for (int row = top + 1; row < bottom; row++) {
                for (int col = left + 1; col < right; col++) {
                    char c = grid[row][col];
                    if (c == ' ' || isLine(c)) {
                        continue;
                    }
                    if (!Character.isLetterOrDigit(c)) {
                        throw new InputFormatException("Unexpected '" + c + "' at line " + (row + 1) + ", column " + (col + 1) + ".");
                    }
                    if (name != 0 && name != c) {
                        throw new InputFormatException("The area starting at line " + (top + 1) + ", column " + (left + 1)
                                + " holds two names, " + name + " and " + c + ". Is a border missing between them?");
                    }
                    name = c;
                }
            }
            if (name == 0) {
                throw new InputFormatException("The area starting at line " + (top + 1) + ", column " + (left + 1)
                        + " has no name. Each piece needs a letter or digit inside it.");
            }
            return name;
        }
    }
}
