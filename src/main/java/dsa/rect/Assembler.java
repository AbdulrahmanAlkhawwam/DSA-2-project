package dsa.rect;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Decides whether a set of pieces can be put together into one rectangle using only
 * straight cuts, and if so builds the tree that does it.
 *
 * <p>Two blocks can be joined side by side when their heights match, or stacked when their
 * widths match; every piece must be used exactly once and nothing may be left over. The
 * search tries every pair of blocks and remembers which multisets of block sizes it has
 * already ruled out, so the same dead end is never explored twice.
 */
public final class Assembler {

    /** Above this many pieces the search can take too long to be useful in an interactive tool. */
    public static final int MAX_PIECES = 12;

    private final boolean allowRotation;
    private final Set<String> deadEnds = new HashSet<>();

    private Assembler(boolean allowRotation) {
        this.allowRotation = allowRotation;
    }

    /**
     * Tries to join all {@code pieces} into one rectangle.
     *
     * @param allowRotation whether pieces (and joined blocks) may be turned 90 degrees
     * @return the tree of one arrangement, or empty if none exists
     */
    public static Optional<RectNode> assemble(List<Piece> pieces, boolean allowRotation) {
        if (pieces.isEmpty()) {
            return Optional.empty();
        }
        if (pieces.size() > MAX_PIECES) {
            throw new IllegalArgumentException("At most " + MAX_PIECES + " pieces can be checked at once.");
        }
        return Optional.ofNullable(new Assembler(allowRotation).search(new ArrayList<>(pieces)));
    }

    private RectNode search(List<RectNode> blocks) {
        if (blocks.size() == 1) {
            return blocks.get(0);
        }
        String key = key(blocks);
        if (!deadEnds.add(key)) {
            return null;
        }
        for (int i = 0; i < blocks.size(); i++) {
            for (int j = i + 1; j < blocks.size(); j++) {
                for (RectNode joined : joins(blocks.get(i), blocks.get(j))) {
                    List<RectNode> next = new ArrayList<>(blocks.size() - 1);
                    for (int k = 0; k < blocks.size(); k++) {
                        if (k != i && k != j) {
                            next.add(blocks.get(k));
                        }
                    }
                    next.add(joined);
                    RectNode result = search(next);
                    if (result != null) {
                        return result;
                    }
                }
            }
        }
        return null;
    }

    private List<RectNode> joins(RectNode a, RectNode b) {
        List<RectNode> result = new ArrayList<>(4);
        addJoins(a, b, result);
        if (allowRotation) {
            addJoins(a, Rotation.clockwise(b), result);
        }
        return result;
    }

    private static void addJoins(RectNode a, RectNode b, List<RectNode> out) {
        if (a.height() == b.height()) {
            out.add(new Cut(CutType.SIDE_BY_SIDE, a, b));
        }
        if (a.width() == b.width()) {
            out.add(new Cut(CutType.STACKED, a, b));
        }
    }

    /** Blocks with the same multiset of sizes behave the same, so they share one key. */
    private String key(List<RectNode> blocks) {
        List<String> sizes = new ArrayList<>(blocks.size());
        for (RectNode block : blocks) {
            int w = block.width();
            int h = block.height();
            if (allowRotation && w > h) {
                int t = w;
                w = h;
                h = t;
            }
            sizes.add(w + "x" + h);
        }
        sizes.sort(null);
        return String.join(",", sizes);
    }
}
