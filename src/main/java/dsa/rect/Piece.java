package dsa.rect;

/**
 * A named rectangle, written {@code A[20,10]} (name, width, height).
 *
 * @param name   a single letter or digit
 * @param width  width in units, at least 1
 * @param height height in units, at least 1
 */
public record Piece(char name, int width, int height) implements RectNode {

    public Piece {
        if (!Character.isLetterOrDigit(name)) {
            throw new IllegalArgumentException("A piece name must be a letter or digit, got '" + name + "'");
        }
        if (width < 1 || height < 1) {
            throw new IllegalArgumentException("Piece " + name + " must have a positive width and height");
        }
    }

    @Override
    public String toString() {
        return name + "[" + width + "," + height + "]";
    }
}
