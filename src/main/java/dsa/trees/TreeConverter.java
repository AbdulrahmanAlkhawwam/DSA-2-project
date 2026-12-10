package dsa.trees;

import java.util.ArrayList;
import java.util.List;

/**
 * Converts between general trees and binary trees using the
 * <em>left-child, right-sibling</em> representation.
 *
 * <p>In the binary tree, a node's left link points to its first child in the general tree
 * and its right link points to its next sibling. The root has no siblings, so its right
 * link is always empty. The conversion keeps every node and the order of children, so
 * converting back gives the original tree.
 */
public final class TreeConverter {

    private TreeConverter() {
    }

    /** General tree to binary tree. */
    public static BinaryNode toBinary(GeneralNode root) {
        return chain(List.of(root), 0);
    }

    /** Builds the binary node for {@code siblings[index]}, linking the later siblings to its right. */
    private static BinaryNode chain(List<GeneralNode> siblings, int index) {
        if (index >= siblings.size()) {
            return null;
        }
        GeneralNode node = siblings.get(index);
        return new BinaryNode(node.label(), chain(node.children(), 0), chain(siblings, index + 1));
    }

    /**
     * Binary tree to general tree.
     *
     * @throws IllegalArgumentException if the root has a right child, which would mean the
     *                                  binary tree describes several trees, not one
     */
    public static GeneralNode toGeneral(BinaryNode root) {
        if (root.right() != null) {
            throw new IllegalArgumentException("The root of a left-child, right-sibling tree cannot have a right child.");
        }
        return expand(root);
    }

    private static GeneralNode expand(BinaryNode node) {
        List<GeneralNode> children = new ArrayList<>();
        for (BinaryNode child = node.left(); child != null; child = child.right()) {
            children.add(expand(child));
        }
        return new GeneralNode(node.label(), children);
    }
}
