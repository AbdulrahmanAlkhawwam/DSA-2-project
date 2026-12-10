package dsa.rect;

/**
 * A node of a rectangle-cutting tree (a "guillotine" tree).
 *
 * <p>Leaves are named {@link Piece pieces}; internal nodes are {@link Cut cuts} that place
 * two sub-trees side by side ({@code |}) or on top of each other ({@code -}).
 */
public sealed interface RectNode permits Piece, Cut {

    /** Width of the smallest rectangle that holds this node. */
    int width();

    /** Height of the smallest rectangle that holds this node. */
    int height();
}
