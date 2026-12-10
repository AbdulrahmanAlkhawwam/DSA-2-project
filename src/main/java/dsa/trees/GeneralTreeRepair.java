package dsa.trees;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Fixes common mistakes in typed or pasted tree definitions, such as other arrow styles
 * ({@code →}, {@code =>}), children separated by spaces or {@code ;}, several definitions
 * on one line, a parent listed on two lines, or list bullets and code fences around the text.
 *
 * <p>Fixes keep the meaning of the definition: the same parents, children and child order.
 */
public final class GeneralTreeRepair {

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

    private static final Pattern ARROWS = Pattern.compile("\\s*(?:→|⟶|➔|➜|=>|[-–—]+\\s*>)\\s*");
    private static final Pattern BULLET = Pattern.compile("^(?:[-*•·]|\\d+[.)])\\s+");
    private static final Pattern NEXT_DEFINITION = Pattern.compile("\\s*[;|]\\s*|\\s+(?=[^\\s,;]+\\s*->)");
    private static final Pattern CHILD_SEPARATORS = Pattern.compile("\\s*[,;،，\\s]\\s*");

    private GeneralTreeRepair() {
    }

    public static Result repair(String input) {
        Set<String> changes = new LinkedHashSet<>();
        String text = (input == null ? "" : input).replace("\r", "");

        List<String> raw = new ArrayList<>();
        for (String line : text.split("\n")) {
            String stripped = line.strip();
            if (stripped.startsWith("```")) {
                changes.add("removed code fences");
                continue;
            }
            raw.add(stripped);
        }

        // Normalise each line, then split lines that hold more than one definition.
        List<String> lines = new ArrayList<>();
        for (String line : raw) {
            if (line.isEmpty() || line.startsWith("#")) {
                lines.add(line);
                continue;
            }
            String fixed = stripQuotes(line, changes);
            String bulletless = BULLET.matcher(fixed).replaceFirst("");
            if (!bulletless.equals(fixed)) {
                changes.add("removed list bullets or numbers");
                fixed = bulletless;
            }
            String arrows = ARROWS.matcher(fixed).replaceAll("->");
            if (!arrows.equals(fixed) && !arrows.equals(fixed.replaceAll("\\s*->\\s*", "->"))) {
                changes.add("wrote arrows as '->'");
            }
            fixed = arrows;
            if (count(fixed, "->") > 1) {
                changes.add("put each parent on its own line");
                for (String part : NEXT_DEFINITION.split(fixed)) {
                    if (!part.isBlank()) {
                        lines.add(part.strip());
                    }
                }
            } else {
                lines.add(fixed);
            }
        }

        // Clean the children lists and merge parents that appear on several lines.
        Map<String, List<String>> merged = new LinkedHashMap<>();
        List<String> output = new ArrayList<>();
        for (String line : lines) {
            int arrow = line.indexOf("->");
            if (line.isEmpty() || line.startsWith("#") || arrow < 0) {
                output.add(line);
                continue;
            }
            String parent = line.substring(0, arrow).strip();
            String rest = line.substring(arrow + 2).strip();
            List<String> children = new ArrayList<>();
            boolean oddSeparators = false;
            for (String child : CHILD_SEPARATORS.split(rest)) {
                if (child.isEmpty()) {
                    oddSeparators = true;
                } else {
                    children.add(child);
                }
            }
            if (oddSeparators || !String.join(",", children).equals(rest.replaceAll("\\s*,\\s*", ","))) {
                changes.add("separated children with ','");
            }
            List<String> existing = merged.get(parent);
            if (existing != null) {
                changes.add("merged lines for the same parent");
                for (String child : children) {
                    if (!existing.contains(child)) {
                        existing.add(child);
                    }
                }
                continue;
            }
            List<String> unique = new ArrayList<>(new LinkedHashSet<>(children));
            if (unique.size() != children.size()) {
                changes.add("removed repeated children");
            }
            merged.put(parent, unique);
            output.add("\u0000" + parent);
        }

        StringBuilder out = new StringBuilder();
        for (String line : output) {
            if (line.startsWith("\u0000")) {
                String parent = line.substring(1);
                out.append(parent).append("->").append(String.join(",", merged.get(parent)));
            } else {
                out.append(line);
            }
            out.append('\n');
        }
        String result = out.toString().replaceAll("\n{3,}", "\n\n").strip() + "\n";
        return new Result(result, List.copyOf(changes));
    }

    private static String stripQuotes(String line, Set<String> changes) {
        if (line.length() >= 2) {
            char first = line.charAt(0);
            char last = line.charAt(line.length() - 1);
            if (first == last && (first == '"' || first == '\'' || first == '`')) {
                changes.add("removed quotes");
                return line.substring(1, line.length() - 1).strip();
            }
        }
        return line;
    }

    private static int count(String text, String part) {
        int count = 0;
        for (int i = text.indexOf(part); i >= 0; i = text.indexOf(part, i + part.length())) {
            count++;
        }
        return count;
    }
}
