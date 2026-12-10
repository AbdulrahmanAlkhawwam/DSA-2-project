package dsa.rect;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Fixes common mistakes in typed or pasted expressions, such as look-alike dashes, sizes
 * written {@code A(20,10)} or {@code A[20x10]}, Arabic digits, or missing closing parentheses.
 *
 * <p>Fixes only change how the expression is written, never what it means, with one
 * exception that is always reported: an operator left dangling at either end is removed.
 */
public final class ExpressionRepair {

    /**
     * The result of {@link #repair}.
     *
     * @param text    the fixed text
     * @param changes one short description per kind of fix, empty if nothing changed
     */
    public record Result(String text, List<String> changes) {

        public boolean changed() {
            return !changes.isEmpty();
        }
    }

    private static final Pattern WRAPPING_QUOTES = Pattern.compile("^([\"'`]+)(.*?)\\1$", Pattern.DOTALL);
    private static final Pattern SIZE_IN_PARENS =
            Pattern.compile("([\\p{L}\\p{N}])\\s*[({]\\s*(\\d+)\\s*[,;xX×*]\\s*(\\d+)\\s*[)}]");
    private static final Pattern SIZE_SEPARATOR = Pattern.compile("\\[\\s*(\\d+)\\s*[;xX×*]\\s*(\\d+)\\s*]");
    private static final Pattern LEADING_OPERATOR = Pattern.compile("^\\s*[|-]\\s*");
    private static final Pattern TRAILING_OPERATOR = Pattern.compile("\\s*[|-]\\s*$");

    private ExpressionRepair() {
    }

    public static Result repair(String input) {
        List<String> changes = new ArrayList<>();
        String text = input == null ? "" : input;

        String stripped = text.strip();
        Matcher quotes = WRAPPING_QUOTES.matcher(stripped);
        if (quotes.matches()) {
            text = quotes.group(2);
            changes.add("removed the surrounding quotes");
        }

        String collapsed = text.replaceAll("\\s+", " ").strip();
        text = collapsed;

        text = replaceChars(text, "–—−‒―‑", '-', "replaced long dashes with '-'", changes);
        text = replaceChars(text, "｜│¦∣", '|', "replaced look-alike bars with '|'", changes);
        text = replaceChars(text, "،，", ',', "replaced Arabic or wide commas with ','", changes);
        text = replaceChars(text, "［【", '[', "replaced wide brackets with '[' and ']'", changes);
        text = replaceChars(text, "］】", ']', null, changes);
        text = replaceChars(text, "（", '(', "replaced wide parentheses with '(' and ')'", changes);
        text = replaceChars(text, "）", ')', null, changes);
        text = arabicDigits(text, changes);

        String sized = SIZE_IN_PARENS.matcher(text).replaceAll("$1[$2,$3]");
        if (!sized.equals(text)) {
            changes.add("wrote sizes as name[width,height]");
            text = sized;
        }
        String separated = SIZE_SEPARATOR.matcher(text).replaceAll("[$1,$2]");
        if (!separated.equals(text)) {
            changes.add("used ',' between width and height");
            text = separated;
        }

        String trimmed = TRAILING_OPERATOR.matcher(LEADING_OPERATOR.matcher(text).replaceFirst("")).replaceFirst("");
        if (!trimmed.equals(text) && !trimmed.isEmpty()) {
            changes.add("removed an operator with nothing on one side");
            text = trimmed;
        }

        text = balance(text, changes);
        return new Result(text, List.copyOf(changes));
    }

    private static String replaceChars(String text, String from, char to, String change, List<String> changes) {
        StringBuilder out = new StringBuilder(text.length());
        boolean replaced = false;
        for (char c : text.toCharArray()) {
            if (from.indexOf(c) >= 0) {
                out.append(to);
                replaced = true;
            } else {
                out.append(c);
            }
        }
        if (replaced && change != null && !changes.contains(change)) {
            changes.add(change);
        }
        return out.toString();
    }

    private static String arabicDigits(String text, List<String> changes) {
        StringBuilder out = new StringBuilder(text.length());
        boolean replaced = false;
        for (char c : text.toCharArray()) {
            if (c >= '٠' && c <= '٩') {
                out.append((char) ('0' + (c - '٠')));
                replaced = true;
            } else if (c >= '۰' && c <= '۹') {
                out.append((char) ('0' + (c - '۰')));
                replaced = true;
            } else {
                out.append(c);
            }
        }
        if (replaced) {
            changes.add("converted Arabic digits to 0-9");
        }
        return out.toString();
    }

    /** Adds missing ')' at the end. Extra ')' are left alone, since where they belong is unclear. */
    private static String balance(String text, List<String> changes) {
        int depth = 0;
        for (char c : text.toCharArray()) {
            if (c == '(') {
                depth++;
            } else if (c == ')') {
                if (depth == 0) {
                    return text;
                }
                depth--;
            }
        }
        if (depth > 0) {
            changes.add(depth == 1 ? "added a missing ')'" : "added " + depth + " missing ')'");
            return text + ")".repeat(depth);
        }
        return text;
    }
}
