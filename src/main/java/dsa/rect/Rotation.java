package dsa.rect;

/** Rotates a rectangle tree by 90 degrees clockwise. */
public final class Rotation {

    private Rotation() {
    }

    /**
     * Returns the tree of the same picture turned a quarter turn clockwise.
     * Side-by-side parts become stacked (left goes on top); stacked parts become
     * side by side (the bottom part moves to the left); every piece swaps width and height.
     */
    public static RectNode clockwise(RectNode node) {
        return switch (node) {
            case Piece piece -> new Piece(piece.name(), piece.height(), piece.width());
            case Cut cut when cut.type() == CutType.SIDE_BY_SIDE ->
                    new Cut(CutType.STACKED, clockwise(cut.first()), clockwise(cut.second()));
            case Cut cut ->
                    new Cut(CutType.SIDE_BY_SIDE, clockwise(cut.second()), clockwise(cut.first()));
        };
    }
}
