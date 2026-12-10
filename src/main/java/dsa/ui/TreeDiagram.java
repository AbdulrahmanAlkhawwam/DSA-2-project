package dsa.ui;

import dsa.rect.Cut;
import dsa.rect.Piece;
import dsa.rect.RectNode;
import dsa.trees.BinaryNode;
import dsa.trees.GeneralNode;

import java.util.ArrayList;
import java.util.List;

/**
 * A tree laid out on a grid, ready to be painted by {@link TreeView}.
 *
 * <p>Each node gets a column ({@code x}, may be fractional) and a level ({@code depth}).
 * General trees and rectangle trees place leaves in consecutive columns and centre each
 * parent over its children; left-child, right-sibling trees use in-order positions, since
 * a node may have only one child and that child must still fall on the correct side.
 */
public final class TreeDiagram {

    public enum NodeStyle { CIRCLE, OPERATOR, PIECE }

    public enum EdgeStyle { PLAIN, FIRST_CHILD, NEXT_SIBLING }

    public record Node(String label, String detail, NodeStyle style, int colorIndex, double x, int depth) {
    }

    public record Edge(int from, int to, EdgeStyle style) {
    }

    private final List<Node> nodes = new ArrayList<>();
    private final List<Edge> edges = new ArrayList<>();
    private double columns;
    private int levels;

    private TreeDiagram() {
    }

    public List<Node> nodes() {
        return nodes;
    }

    public List<Edge> edges() {
        return edges;
    }

    /** Number of columns the diagram spans. */
    public double columns() {
        return columns;
    }

    /** Number of levels the diagram spans. */
    public int levels() {
        return levels;
    }

    public boolean hasStyledEdges() {
        return edges.stream().anyMatch(e -> e.style() != EdgeStyle.PLAIN);
    }

    private int add(Node node) {
        nodes.add(node);
        columns = Math.max(columns, node.x() + 1);
        levels = Math.max(levels, node.depth() + 1);
        return nodes.size() - 1;
    }

    // ---------------------------------------------------------------- general trees

    public static TreeDiagram general(GeneralNode root) {
        TreeDiagram diagram = new TreeDiagram();
        diagram.placeGeneral(root, 0, new int[]{0});
        return diagram;
    }

    /** Returns the index of the added node; {@code nextLeaf[0]} is the next free column. */
    private int placeGeneral(GeneralNode node, int depth, int[] nextLeaf) {
        if (node.isLeaf()) {
            return add(new Node(node.label(), null, NodeStyle.CIRCLE, 0, nextLeaf[0]++, depth));
        }
        List<Integer> children = new ArrayList<>();
        for (GeneralNode child : node.children()) {
            children.add(placeGeneral(child, depth + 1, nextLeaf));
        }
        double x = (nodes.get(children.get(0)).x() + nodes.get(children.get(children.size() - 1)).x()) / 2;
        int index = add(new Node(node.label(), null, NodeStyle.CIRCLE, 0, x, depth));
        for (int child : children) {
            edges.add(new Edge(index, child, EdgeStyle.PLAIN));
        }
        return index;
    }

    // ---------------------------------------------------------------- binary trees

    /** A binary tree whose left links mean "first child" and right links mean "next sibling". */
    public static TreeDiagram leftChildRightSibling(BinaryNode root) {
        TreeDiagram diagram = new TreeDiagram();
        diagram.placeBinary(root, 0, new int[]{0});
        return diagram;
    }

    private int placeBinary(BinaryNode node, int depth, int[] column) {
        int left = node.left() == null ? -1 : placeBinary(node.left(), depth + 1, column);
        int index = add(new Node(node.label(), null, NodeStyle.CIRCLE, 1, column[0]++, depth));
        int right = node.right() == null ? -1 : placeBinary(node.right(), depth + 1, column);
        if (left >= 0) {
            edges.add(new Edge(index, left, EdgeStyle.FIRST_CHILD));
        }
        if (right >= 0) {
            edges.add(new Edge(index, right, EdgeStyle.NEXT_SIBLING));
        }
        return index;
    }

    // ---------------------------------------------------------------- rectangle trees

    public static TreeDiagram rectangles(RectNode root) {
        TreeDiagram diagram = new TreeDiagram();
        diagram.placeRect(root, 0, new int[]{0}, new int[]{0});
        return diagram;
    }

    private int placeRect(RectNode node, int depth, int[] column, int[] pieceIndex) {
        return switch (node) {
            case Piece piece -> add(new Node(String.valueOf(piece.name()), piece.width() + " × " + piece.height(),
                    NodeStyle.PIECE, pieceIndex[0]++, column[0]++, depth));
            case Cut cut -> {
                // Every cut has exactly two parts, so centring it over them never overlaps.
                int left = placeRect(cut.first(), depth + 1, column, pieceIndex);
                int right = placeRect(cut.second(), depth + 1, column, pieceIndex);
                double x = (nodes.get(left).x() + nodes.get(right).x()) / 2;
                int index = add(new Node(String.valueOf(cut.type().symbol()), null, NodeStyle.OPERATOR, 0, x, depth));
                edges.add(new Edge(index, left, EdgeStyle.PLAIN));
                edges.add(new Edge(index, right, EdgeStyle.PLAIN));
                yield index;
            }
        };
    }
}
