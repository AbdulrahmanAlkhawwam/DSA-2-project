package dsa.trees;

import dsa.common.InputFormatException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Reads and writes general trees as text, one parent per line:
 * <pre>
 * A-&gt;B,C,D
 * B-&gt;E,F
 * D-&gt;H,I,J
 * </pre>
 * Children keep the order they are listed in. Blank lines and lines starting with
 * {@code #} are ignored. A tree with a single node is written as just its label.
 */
public final class GeneralTreeFormat {

    private static final String ARROW = "->";

    private GeneralTreeFormat() {
    }

    public static GeneralNode parse(String text) throws InputFormatException {
        Map<String, List<String>> children = new LinkedHashMap<>();
        Map<String, String> parentOf = new HashMap<>();
        Set<String> seen = new LinkedHashSet<>();

        String[] lines = (text == null ? "" : text).replace("\r", "").split("\n");
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].strip();
            int lineNo = i + 1;
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            int arrow = line.indexOf(ARROW);
            if (arrow < 0) {
                if (line.matches(".*[\\s,;>→].*")) {
                    throw new InputFormatException("Line " + lineNo + ": expected parent->children, e.g. A->B,C.");
                }
                String label = checkLabel(line, lineNo);
                seen.add(label);
                continue;
            }
            String parent = checkLabel(line.substring(0, arrow).strip(), lineNo);
            if (children.containsKey(parent)) {
                throw new InputFormatException("Line " + lineNo + ": the children of " + parent + " are already listed. Put them on one line.");
            }
            List<String> list = new ArrayList<>();
            String rest = line.substring(arrow + ARROW.length()).strip();
            if (!rest.isEmpty()) {
                for (String part : rest.split(",", -1)) {
                    String child = checkLabel(part.strip(), lineNo);
                    if (child.equals(parent)) {
                        throw new InputFormatException("Line " + lineNo + ": " + parent + " cannot be its own child.");
                    }
                    String previous = parentOf.putIfAbsent(child, parent);
                    if (previous != null) {
                        throw new InputFormatException("Line " + lineNo + ": " + child + " already has the parent " + previous
                                + ". In a tree every node has only one parent.");
                    }
                    list.add(child);
                }
            }
            children.put(parent, list);
            seen.add(parent);
            seen.addAll(list);
        }

        if (seen.isEmpty()) {
            throw new InputFormatException("The tree is empty. Write one line per parent, e.g. A->B,C");
        }
        List<String> roots = new ArrayList<>();
        for (String label : seen) {
            if (!parentOf.containsKey(label)) {
                roots.add(label);
            }
        }
        if (roots.isEmpty()) {
            throw new InputFormatException("Every node has a parent, so the links form a cycle. A tree needs exactly one root.");
        }
        if (roots.size() > 1) {
            throw new InputFormatException("These nodes have no parent: " + String.join(", ", roots)
                    + ". A tree needs exactly one root.");
        }
        GeneralNode root = build(roots.get(0), children, new HashSet<>());
        if (root.size() != seen.size()) {
            throw new InputFormatException("Some nodes are not connected to the root " + roots.get(0) + "; their links form a cycle.");
        }
        return root;
    }

    private static GeneralNode build(String label, Map<String, List<String>> children, Set<String> path) {
        path.add(label);
        List<GeneralNode> nodes = new ArrayList<>();
        for (String child : children.getOrDefault(label, List.of())) {
            if (!path.contains(child)) {
                nodes.add(build(child, children, path));
            }
        }
        path.remove(label);
        return new GeneralNode(label, nodes);
    }

    private static String checkLabel(String label, int lineNo) throws InputFormatException {
        if (label.isEmpty()) {
            throw new InputFormatException("Line " + lineNo + ": a node name is missing. Check for an extra comma or an empty side of '->'.");
        }
        if (label.contains(">") || label.contains(",") || label.contains("-")) {
            throw new InputFormatException("Line " + lineNo + ": '" + label + "' is not a valid name. Use letters or digits.");
        }
        return label;
    }

    /** Writes a tree in pre-order: each parent's line comes before its children's lines. */
    public static String format(GeneralNode root) {
        if (root.isLeaf()) {
            return root.label() + "\n";
        }
        StringBuilder out = new StringBuilder();
        write(root, out);
        return out.toString();
    }

    private static void write(GeneralNode node, StringBuilder out) {
        if (node.isLeaf()) {
            return;
        }
        out.append(node.label()).append(ARROW);
        for (int i = 0; i < node.children().size(); i++) {
            if (i > 0) {
                out.append(',');
            }
            out.append(node.children().get(i).label());
        }
        out.append('\n');
        for (GeneralNode child : node.children()) {
            write(child, out);
        }
    }
}
