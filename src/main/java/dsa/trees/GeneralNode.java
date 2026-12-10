package dsa.trees;

import java.util.List;
import java.util.Objects;

/**
 * A node of a general (n-ary) tree: a label and any number of ordered children.
 *
 * @param label    the node's name, never blank
 * @param children the children from left to right
 */
public record GeneralNode(String label, List<GeneralNode> children) {

    public GeneralNode {
        Objects.requireNonNull(label, "label");
        if (label.isBlank()) {
            throw new IllegalArgumentException("A node label cannot be blank");
        }
        children = List.copyOf(children);
    }

    public GeneralNode(String label) {
        this(label, List.of());
    }

    public boolean isLeaf() {
        return children.isEmpty();
    }

    /** Number of nodes in this sub-tree. */
    public int size() {
        int size = 1;
        for (GeneralNode child : children) {
            size += child.size();
        }
        return size;
    }

    /** Number of levels in this sub-tree (a single node has height 1). */
    public int height() {
        int max = 0;
        for (GeneralNode child : children) {
            max = Math.max(max, child.height());
        }
        return max + 1;
    }
}
