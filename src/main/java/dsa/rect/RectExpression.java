package dsa.rect;

import dsa.common.InputFormatException;

import java.util.ArrayList;
import java.util.List;

/**
 * Converts between rectangle trees and their text form.
 *
 * <p>Grammar (spaces are ignored, operators are left-associative):
 * <pre>
 *   expression := operand ( ('|' | '-') operand )*
 *   operand    := '(' expression ')' | piece
 *   piece      := name '[' width ',' height ']'
 * </pre>
 * Example: {@code (A[20,10] | (B[20,10] | C[30,10])) - (D[30,50] | (E[40,30] - F[40,20]))}
 */
public final class RectExpression {

    private RectExpression() {
    }

    /** Parses an expression into a tree. */
    public static RectNode parse(String text) throws InputFormatException {
        Parser parser = new Parser(text == null ? "" : text);
        parser.skipSpaces();
        if (parser.atEnd()) {
            throw new InputFormatException("The expression is empty. Try something like A[20,10] | B[30,10].");
        }
        RectNode root = parser.expression();
        parser.skipSpaces();
        if (!parser.atEnd()) {
            char c = parser.peek();
            throw parser.error(c == ')' ? "There is a ')' without a matching '('" : "Unexpected '" + c + "'");
        }
        return root;
    }

    /** Parses a list of pieces separated by commas, spaces or new lines, e.g. {@code A[2,3], B[4,3]}. */
    public static List<Piece> parsePieces(String text) throws InputFormatException {
        Parser parser = new Parser(text == null ? "" : text);
        List<Piece> pieces = new ArrayList<>();
        while (true) {
            parser.skipSeparators();
            if (parser.atEnd()) {
                break;
            }
            pieces.add(parser.piece());
        }
        if (pieces.isEmpty()) {
            throw new InputFormatException("Enter at least one piece, e.g. A[20,10], B[20,10].");
        }
        return pieces;
    }

    /** Writes a tree as an expression. Nested cuts are wrapped in parentheses. */
    public static String format(RectNode node) {
        StringBuilder out = new StringBuilder();
        write(node, out, false);
        return out.toString();
    }

    private static void write(RectNode node, StringBuilder out, boolean nested) {
        switch (node) {
            case Piece piece -> out.append(piece);
            case Cut cut -> {
                if (nested) {
                    out.append('(');
                }
                write(cut.first(), out, true);
                out.append(' ').append(cut.type().symbol()).append(' ');
                write(cut.second(), out, true);
                if (nested) {
                    out.append(')');
                }
            }
        }
    }

    /** Lists the pieces of a tree from left to right. */
    public static List<Piece> pieces(RectNode node) {
        List<Piece> result = new ArrayList<>();
        collect(node, result);
        return result;
    }

    private static void collect(RectNode node, List<Piece> out) {
        switch (node) {
            case Piece piece -> out.add(piece);
            case Cut cut -> {
                collect(cut.first(), out);
                collect(cut.second(), out);
            }
        }
    }

    /** Number of levels in the tree (a single piece has depth 1). */
    public static int depth(RectNode node) {
        return switch (node) {
            case Piece piece -> 1;
            case Cut cut -> 1 + Math.max(depth(cut.first()), depth(cut.second()));
        };
    }

    /** Recursive-descent parser over a single string. */
    private static final class Parser {
        private final String text;
        private int pos;

        Parser(String text) {
            this.text = text;
        }

        RectNode expression() throws InputFormatException {
            RectNode left = operand();
            while (true) {
                skipSpaces();
                if (atEnd() || peek() == ')') {
                    return left;
                }
                CutType type = CutType.fromSymbol(peek());
                if (type == null) {
                    throw error("Expected '|' or '-' between parts, found '" + peek() + "'");
                }
                pos++;
                skipSpaces();
                if (atEnd() || peek() == ')') {
                    throw error("'" + type.symbol() + "' needs a part on both sides");
                }
                left = new Cut(type, left, operand());
            }
        }

        RectNode operand() throws InputFormatException {
            skipSpaces();
            if (atEnd()) {
                throw error("Expected a piece or '(' but the expression ended");
            }
            char c = peek();
            if (c == '(') {
                int open = pos;
                pos++;
                skipSpaces();
                if (!atEnd() && peek() == ')') {
                    throw error("Empty parentheses '()'");
                }
                RectNode inner = expression();
                skipSpaces();
                if (atEnd() || peek() != ')') {
                    pos = open;
                    throw error("This '(' is never closed");
                }
                pos++;
                return inner;
            }
            if (CutType.fromSymbol(c) != null) {
                throw error("'" + c + "' needs a part on both sides");
            }
            return piece();
        }

        Piece piece() throws InputFormatException {
            skipSpaces();
            if (atEnd() || !Character.isLetterOrDigit(peek())) {
                throw error(atEnd() ? "Expected a piece like A[20,10]" : "Expected a piece like A[20,10], found '" + peek() + "'");
            }
            char name = text.charAt(pos++);
            expect('[', "after the name " + name);
            int width = number("width of " + name);
            expect(',', "between the width and height of " + name);
            int height = number("height of " + name);
            expect(']', "after the height of " + name);
            return new Piece(name, width, height);
        }

        private int number(String what) throws InputFormatException {
            skipSpaces();
            int start = pos;
            while (!atEnd() && Character.isDigit(peek())) {
                pos++;
            }
            if (start == pos) {
                throw error("Expected a number for the " + what);
            }
            String digits = text.substring(start, pos);
            int value;
            try {
                value = Integer.parseInt(digits);
            } catch (NumberFormatException e) {
                pos = start;
                throw error("The " + what + " is too large");
            }
            if (value < 1) {
                pos = start;
                throw error("The " + what + " must be at least 1");
            }
            return value;
        }

        private void expect(char expected, String where) throws InputFormatException {
            skipSpaces();
            if (atEnd() || peek() != expected) {
                throw error("Expected '" + expected + "' " + where);
            }
            pos++;
        }

        void skipSpaces() {
            while (!atEnd() && Character.isWhitespace(peek())) {
                pos++;
            }
        }

        void skipSeparators() {
            while (!atEnd() && (Character.isWhitespace(peek()) || peek() == ',' || peek() == ';')) {
                pos++;
            }
        }

        boolean atEnd() {
            return pos >= text.length();
        }

        char peek() {
            return text.charAt(pos);
        }

        InputFormatException error(String message) {
            return new InputFormatException(message + " (at character " + (Math.min(pos, text.length()) + 1) + ").");
        }
    }
}
