package dsa.rect;

/** How the two parts of a {@link Cut} are joined. */
public enum CutType {

    /** The first part sits to the left of the second: widths add up, heights must match. */
    SIDE_BY_SIDE('|'),

    /** The first part sits on top of the second: heights add up, widths must match. */
    STACKED('-');

    private final char symbol;

    CutType(char symbol) {
        this.symbol = symbol;
    }

    /** The character used for this cut in expressions and drawings. */
    public char symbol() {
        return symbol;
    }

    /** Returns the cut type written as {@code symbol}, or {@code null} if there is none. */
    public static CutType fromSymbol(char symbol) {
        for (CutType type : values()) {
            if (type.symbol == symbol) {
                return type;
            }
        }
        return null;
    }
}
