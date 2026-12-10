package dsa;

import dsa.common.InputFormatException;
import dsa.rect.AsciiDrawing;
import dsa.rect.Assembler;
import dsa.rect.Cut;
import dsa.rect.ExpressionRepair;
import dsa.rect.CutType;
import dsa.rect.Layout;
import dsa.rect.Piece;
import dsa.rect.RectExpression;
import dsa.rect.RectNode;
import dsa.rect.Rotation;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

final class RectTests {

    static final String SAMPLE = "(A[20,10] | (B[20,10] | C[30,10])) - (D[30,50] | (E[40,30] - F[40,20]))";

    private RectTests() {
    }

    static void testParseAndFormatRoundTrip() throws Exception {
        RectNode tree = RectExpression.parse(SAMPLE);
        Check.equal(SAMPLE, RectExpression.format(tree));
        Check.equal(SAMPLE, RectExpression.format(RectExpression.parse(" ( A [20 , 10]|(B[20,10]|C[30,10]))-(D[30,50]|(E[40,30]-F[40,20])) ")));
    }

    static void testOperatorsAreLeftAssociative() throws Exception {
        RectNode tree = RectExpression.parse("A[1,1] | B[1,1] - C[2,1]");
        Check.isTrue(tree instanceof Cut cut && cut.type() == CutType.STACKED && cut.first() instanceof Cut,
                "A | B - C should read as (A | B) - C");
    }

    static void testSizes() throws Exception {
        RectNode tree = RectExpression.parse(SAMPLE);
        Check.equal(70, tree.width());
        Check.equal(60, tree.height());
        Check.equal(6, RectExpression.pieces(tree).size());
        Check.equal(4, RectExpression.depth(tree));
    }

    static void testParseErrors() {
        for (String bad : new String[]{"", "  ", "A", "A[1]", "A[0,2]", "A[1,1] |", "| A[1,1]", "(A[1,1]", "A[1,1])",
                "()", "A[1,1] B[1,1]", "A[1,1] * B[1,1]"}) {
            String message = Check.fails(InputFormatException.class, () -> RectExpression.parse(bad));
            Check.isTrue(message != null && !message.isBlank(), "no message for '" + bad + "'");
        }
    }

    static void testLayoutStretchesPiecesToFill() throws Exception {
        List<Layout.Placement> placements = Layout.of(RectExpression.parse("A[10,5] - B[20,5]"));
        Check.equal(new Layout.Placement(new Piece('A', 10, 5), 0, 0, 20, 5), placements.get(0));
        Check.equal(new Layout.Placement(new Piece('B', 20, 5), 0, 5, 20, 5), placements.get(1));
    }

    static void testRenderMatchesOriginalSampleFile() throws Exception {
        String expected = Files.readString(Path.of("examples/drawings/sample-a.txt"));
        Check.equal(expected, AsciiDrawing.renderText(RectExpression.parse(SAMPLE)));
    }

    static void testDrawingRoundTrips() throws Exception {
        for (String file : new String[]{"examples/drawings/sample-a.txt", "examples/drawings/sample-b.txt"}) {
            String drawing = Files.readString(Path.of(file));
            RectNode tree = AsciiDrawing.parse(drawing);
            Check.equal(drawing, AsciiDrawing.renderText(tree));
        }
        Check.equal(SAMPLE, RectExpression.format(AsciiDrawing.parse(Files.readString(Path.of("examples/drawings/sample-a.txt")))));
    }

    static void testDrawingErrors() {
        Check.fails(InputFormatException.class, () -> AsciiDrawing.parse(""));
        Check.fails(InputFormatException.class, () -> AsciiDrawing.parse("-----\n|A  |\n|   |\n"));
        Check.fails(InputFormatException.class, () -> AsciiDrawing.parse("-----\n|   |\n|   |\n-----\n"));
        Check.fails(InputFormatException.class, () -> AsciiDrawing.parse("-----\n|A B|\n|   |\n-----\n"));
        Check.fails(IllegalArgumentException.class, () -> AsciiDrawing.render(RectExpression.parse("A[2,5] | B[5,5]")));
    }

    static void testRotation() throws Exception {
        RectNode tree = RectExpression.parse(SAMPLE);
        RectNode once = Rotation.clockwise(tree);
        Check.equal(tree.height(), once.width());
        Check.equal(tree.width(), once.height());
        RectNode four = Rotation.clockwise(Rotation.clockwise(Rotation.clockwise(once)));
        Check.equal(tree, four);
        Check.equal("A[5,3] - B[5,2]", RectExpression.format(Rotation.clockwise(RectExpression.parse("A[3,5] | B[2,5]"))));
        Check.equal("B[3,2] | A[3,4]", RectExpression.format(Rotation.clockwise(RectExpression.parse("A[4,3] - B[2,3]"))));
    }

    static void testAssembleFindsArrangement() throws Exception {
        List<Piece> pieces = RectExpression.parsePieces(Files.readString(Path.of("examples/expressions/pieces.txt")));
        Optional<RectNode> result = Assembler.assemble(pieces, false);
        Check.isTrue(result.isPresent(), "the sample pieces fit together");
        RectNode tree = result.get();
        Check.equal(70 * 60, tree.width() * tree.height());
        Check.equal(6, RectExpression.pieces(tree).size());
    }

    static void testAssembleRejectsImpossibleSets() throws Exception {
        Check.isTrue(Assembler.assemble(RectExpression.parsePieces("A[2,3] B[4,5]"), false).isEmpty(), "different sides never fit");
        Check.isTrue(Assembler.assemble(RectExpression.parsePieces("A[2,3] B[2,4]"), false).isPresent(), "equal widths stack");
        Check.isTrue(Assembler.assemble(RectExpression.parsePieces("A[2,3] B[3,4]"), false).isEmpty(), "needs rotation");
        Check.isTrue(Assembler.assemble(RectExpression.parsePieces("A[2,3] B[3,4]"), true).isPresent(), "fits once rotated");
    }

    static void testParsePieces() throws Exception {
        List<Piece> pieces = RectExpression.parsePieces("A[1,2],B[3,4]\nC[5,6]; D[7,8]");
        Check.equal(List.of(new Piece('A', 1, 2), new Piece('B', 3, 4), new Piece('C', 5, 6), new Piece('D', 7, 8)), pieces);
        Check.fails(InputFormatException.class, () -> RectExpression.parsePieces(" , "));
    }

    static void testRepairFixesCommonMistakes() throws Exception {
        String[][] cases = {
                {"(A(20,10) | B[20x10]) – C[40×5]", "(A[20,10] | B[20,10]) - C[40,5]"},
                {"`A[٢٠,١٠] ｜ B[20،10]`", "A[20,10] | B[20,10]"},
                {"(A[1,1] | (B[1,1] - C[1,1]", "(A[1,1] | (B[1,1] - C[1,1]))"},
                {"A[3,3] | B[3,3] |", "A[3,3] | B[3,3]"},
                {"A[3,3]\n|\nB[3,3]", "A[3,3] | B[3,3]"},
        };
        for (String[] c : cases) {
            ExpressionRepair.Result result = ExpressionRepair.repair(c[0]);
            Check.equal(c[1], result.text());
            RectExpression.parse(result.text());
        }
        Check.isTrue(!ExpressionRepair.repair(SAMPLE).changed(), "a valid expression needs no fixes");
        Check.isTrue(ExpressionRepair.repair("A[1,1] - B[1,1]").changes().isEmpty(), "plain '-' is not a long dash");
    }
}
