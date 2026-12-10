package dsa;

import dsa.common.InputFormatException;
import dsa.trees.BinaryNode;
import dsa.trees.GeneralNode;
import dsa.trees.GeneralTreeFormat;
import dsa.trees.GeneralTreeRepair;
import dsa.trees.TreeConverter;

import java.nio.file.Files;
import java.nio.file.Path;

final class TreeTests {

    private TreeTests() {
    }

    static void testParseSample() throws Exception {
        GeneralNode root = GeneralTreeFormat.parse(Files.readString(Path.of("examples/trees/sample.txt")));
        Check.equal("A", root.label());
        Check.equal(3, root.children().size());
        Check.equal(11, root.size());
        Check.equal(4, root.height());
    }

    static void testFormatRoundTrip() throws Exception {
        for (String file : new String[]{"examples/trees/sample.txt", "examples/trees/larger.txt"}) {
            String text = Files.readString(Path.of(file));
            Check.equal(text, GeneralTreeFormat.format(GeneralTreeFormat.parse(text)));
        }
        Check.equal("X\n", GeneralTreeFormat.format(GeneralTreeFormat.parse("X")));
    }

    static void testRootDoesNotNeedToBeFirstLine() throws Exception {
        GeneralNode root = GeneralTreeFormat.parse("B->C\n# comment\n\nA->B,D\n");
        Check.equal("A", root.label());
        Check.equal("A->B,D\nB->C\n", GeneralTreeFormat.format(root));
    }

    static void testLeftChildRightSibling() throws Exception {
        GeneralNode root = GeneralTreeFormat.parse("A->B,C,D\nB->E,F");
        BinaryNode binary = TreeConverter.toBinary(root);
        Check.equal("A", binary.label());
        Check.equal(null, binary.right());
        Check.equal("B", binary.left().label());
        Check.equal("E", binary.left().left().label());
        Check.equal("F", binary.left().left().right().label());
        Check.equal("C", binary.left().right().label());
        Check.equal("D", binary.left().right().right().label());
        Check.equal(root.size(), binary.size());
    }

    static void testConversionRoundTrip() throws Exception {
        for (String file : new String[]{"examples/trees/sample.txt", "examples/trees/larger.txt"}) {
            GeneralNode root = GeneralTreeFormat.parse(Files.readString(Path.of(file)));
            Check.equal(root, TreeConverter.toGeneral(TreeConverter.toBinary(root)));
        }
    }

    static void testRejectsRootWithSibling() {
        Check.fails(IllegalArgumentException.class,
                () -> TreeConverter.toGeneral(new BinaryNode("A", null, new BinaryNode("B"))));
    }

    static void testParseErrors() {
        String[] bad = {
                "",
                "A->B\nC->D",          // two roots
                "A->B\nB->A",          // cycle
                "A->B\nC->B\nA2->C",   // two parents
                "A->B\nA->C",          // parent listed twice
                "A->B,,C",             // empty name
                "A->A",                // own child
                "->B",                 // missing parent
        };
        for (String text : bad) {
            String message = Check.fails(InputFormatException.class, () -> GeneralTreeFormat.parse(text));
            Check.isTrue(message != null && !message.isBlank(), "no message for '" + text + "'");
        }
    }

    static void testRepairFixesCommonMistakes() throws Exception {
        String[][] cases = {
                {"A → B, C, D\nB => E F", "A->B,C,D\nB->E,F\n"},
                {"```\n- A->B;C\n- B->D\n```", "A->B,C\nB->D\n"},
                {"A->B,C; B->D,E", "A->B,C\nB->D,E\n"},
                {"A->B,C B->D", "A->B,C\nB->D\n"},
                {"A->B\nA->C,B\n1. C->D", "A->B,C\nC->D\n"},
                {"A->B,,C,", "A->B,C\n"},
                {"`A—>B`", "A->B\n"},
        };
        for (String[] c : cases) {
            GeneralTreeRepair.Result result = GeneralTreeRepair.repair(c[0]);
            Check.equal(c[1], result.text());
            Check.isTrue(result.changed(), "no change reported for " + c[0]);
            GeneralTreeFormat.parse(result.text());
        }
        Check.isTrue(!GeneralTreeRepair.repair("A->B,C\nB->D\n").changed(), "a valid tree needs no fixes");
        Check.isTrue(!GeneralTreeRepair.repair("A -> B, C").changed(), "spaces alone are not a mistake");
    }
}
