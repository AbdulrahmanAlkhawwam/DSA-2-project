package dsa.trees;

import java.util.Objects;

/**
 * A node of a binary tree.
 *
 * @param label the node's name
 * @param left  left child, or {@code null}
 * @param right right child, or {@code null}
 */
public record BinaryNode(String label, BinaryNode left, BinaryNode right) {

    public BinaryNode {
        Objects.requireNonNull(label, "label");
    }

    public BinaryNode(String label) {
        this(label, null, null);
    }

    /** Number of nodes in this sub-tree. */
    public int size() {
        return 1 + (left == null ? 0 : left.size()) + (right == null ? 0 : right.size());
    }

    /** Number of levels in this sub-tree (a single node has height 1). */
    public int height() {
        return 1 + Math.max(left == null ? 0 : left.height(), right == null ? 0 : right.height());
    }
}
