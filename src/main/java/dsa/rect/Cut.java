package dsa.rect;

import java.util.Objects;

/**
 * Two sub-trees joined by a cut.
 *
 * @param type   whether the parts sit side by side or stacked
 * @param first  the left part ({@code |}) or the top part ({@code -})
 * @param second the right part ({@code |}) or the bottom part ({@code -})
 */
public record Cut(CutType type, RectNode first, RectNode second) implements RectNode {

    public Cut {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(first, "first");
        Objects.requireNonNull(second, "second");
    }

    @Override
    public int width() {
        return type == CutType.SIDE_BY_SIDE
                ? first.width() + second.width()
                : Math.max(first.width(), second.width());
    }

    @Override
    public int height() {
        return type == CutType.STACKED
                ? first.height() + second.height()
                : Math.max(first.height(), second.height());
    }

    @Override
    public String toString() {
        return RectExpression.format(this);
    }
}
