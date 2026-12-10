package dsa.rect;

import java.util.ArrayList;
import java.util.List;

/**
 * Places every piece of a tree inside the tree's bounding rectangle.
 *
 * <p>A cut splits its area exactly where its first part ends; each part then fills the whole
 * area it is given. So a piece that is smaller than the space next to it is stretched to fill
 * it, which is what a real guillotine cut through a sheet would produce.
 */
public final class Layout {

    /** A piece and the region it occupies. Coordinates grow right and down from (0, 0). */
    public record Placement(Piece piece, int x, int y, int width, int height) {
    }

    private Layout() {
    }

    public static List<Placement> of(RectNode root) {
        List<Placement> placements = new ArrayList<>();
        place(root, 0, 0, root.width(), root.height(), placements);
        return placements;
    }

    private static void place(RectNode node, int x, int y, int width, int height, List<Placement> out) {
        switch (node) {
            case Piece piece -> out.add(new Placement(piece, x, y, width, height));
            case Cut cut when cut.type() == CutType.SIDE_BY_SIDE -> {
                int firstWidth = cut.first().width();
                place(cut.first(), x, y, firstWidth, height, out);
                place(cut.second(), x + firstWidth, y, width - firstWidth, height, out);
            }
            case Cut cut -> {
                int firstHeight = cut.first().height();
                place(cut.first(), x, y, width, firstHeight, out);
                place(cut.second(), x, y + firstHeight, width, height - firstHeight, out);
            }
        }
    }
}
