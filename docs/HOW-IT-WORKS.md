# How Tree Lab works

A tour of every feature, with what the app does behind the scenes. For setup and
file formats, see the [README](../README.md).

- [1 · Rectangle cutting](#1--rectangle-cutting)
  - [Writing an expression](#writing-an-expression)
  - [The three views](#the-three-views)
  - [Live checking, Paste and Fix](#live-checking-paste-and-fix)
  - [Rotating](#rotating)
  - [Reading a text drawing](#reading-a-text-drawing)
  - [Assembling pieces](#assembling-pieces)
- [2 · General ↔ binary tree](#2--general--binary-tree)
  - [Writing a tree](#writing-a-tree)
  - [The conversion](#the-conversion)
  - [Live checking, Paste and Fix](#live-checking-paste-and-fix-1)
- [Code map](#code-map)

---

## 1 · Rectangle cutting

A big rectangle is cut, again and again, into smaller named pieces. Every cut is either
**vertical** (two parts side by side) or **horizontal** (one part on top of the other),
so the whole picture is a **binary tree**: cuts are inner nodes and pieces are leaves.

![Rectangle cutting tab](screenshots/rectangles.png)

### Writing an expression

| Write | Means |
|---|---|
| `A[20,10]` | a piece named `A`, 20 wide and 10 high |
| `X \| Y` | `X` on the left, `Y` on the right (widths add up) |
| `X - Y` | `X` on top, `Y` below (heights add up) |
| `( … )` | groups a part, like in maths |

Without parentheses, operators are read left to right: `A | B | C` means `(A | B) | C`.

Press **Build** or Enter to read the expression. The app tidies the spacing and puts
parentheses around every nested cut, so the expression always shows the exact tree.

### The three views

- **Cutting tree:** the binary tree. Dark circles are cuts (`|` or `-`); coloured boxes are
  pieces with their sizes.
- **Layout:** the pieces drawn to scale, with the total size underneath.
- **Text drawing:** the same picture as plain text, one character per unit, in the format
  the original assignment used. **Copy** puts it on the clipboard.

If the two parts of a cut don't match (for example, a 20-wide piece on top of a 40-wide
one), each part **stretches** to fill the space it's given, so the picture is always a
full rectangle. The extra space goes to the second part of the cut. Here the bottom row
`C | D` is only 30 wide but sits under a 50-wide top row, so `D` stretches from 20 to 40
wide:

![Pieces stretched to fill their space](screenshots/rectangles-stretched.png)

### Live checking, Paste and Fix

The expression is checked about 0.3 seconds after you stop typing. If it's valid, the
three views update straight away. If it isn't, the field turns red and the message under
it says what's wrong and where:

![An invalid expression](screenshots/expression-invalid.png)

Many mistakes come from copying text out of a document or chat. When the app can repair
the expression, a **Fix** button appears:

![A fixable mistake shows the Fix button](screenshots/expression-error.png)

Pressing **Fix** applies the repairs, builds, and lists what it changed:

![After pressing Fix](screenshots/expression-fixed.png)

**Paste** replaces the expression with the clipboard and applies the same repairs.
**Build** applies them too, but only when they make the expression valid.

What gets repaired:

| Mistake | Becomes |
|---|---|
| `A(20,10)` or `A{20,10}` | `A[20,10]` |
| `A[20x10]`, `A[20×10]`, `A[20*10]`, `A[20;10]` | `A[20,10]` |
| Long dashes `–` `—` and look-alike bars `｜` | `-` and `\|` |
| Arabic digits `٢٠` and comma `،`, full-width brackets | `20`, `,`, `[ ] ( )` |
| Quotes or backticks around the whole expression | removed |
| An operator left at the start or end, e.g. `A[1,1] \|` | removed |
| Missing closing `)` | added at the end |

Repairs never change piece names, sizes or the order of the pieces.

**Warnings** (amber dot) don't stop the build, but point out something odd:

- the same name is used for two pieces;
- the text drawing can't be shown, because a piece is smaller than 3 × 3 (too small for
  its borders and name) or the drawing would be over 250,000 characters.

### Rotating

**Rotate 90°** turns the whole picture a quarter turn clockwise. It works on the tree,
not on pixels:

- a piece swaps its width and height;
- a side-by-side cut `L | R` becomes a stacked cut with `L` on top;
- a stacked cut `T - B` becomes a side-by-side cut with `B` on the left.

Rotating four times gives back the original expression.

![After one rotation](screenshots/rectangles-rotated.png)

### Reading a text drawing

**Open drawing…** reads a text drawing like the one in the third panel, and rebuilds the
tree from it:

```text
----------------------------------------------------------------------
|A                  |B                  |C                           |
|                   |                   |                            |
...
----------------------------------------------------------------------
|D                            |E                                     |
```

The reader looks for a line that crosses the whole region from edge to edge. A full
horizontal line means a `-` cut and a full vertical line means a `|` cut. It splits the
region there and repeats on each half until only single pieces are left. Their names
and sizes come from the letters and the distances between lines.

### Assembling pieces

**Assemble pieces…** asks the opposite question: given a list of pieces such as
`A[20,10] B[20,10] C[40,30]`, can they be put together into one rectangle, without gaps?

The search repeatedly joins two parts with the same width (stacking them) or the same
height (side by side), and remembers combinations that led nowhere so it doesn't try
them twice. With **Pieces may be rotated** ticked, it may also turn pieces a quarter turn.
If it succeeds, the arrangement opens in the main window. The search is limited to 12
pieces to stay fast.

---

## 2 · General ↔ binary tree

A **general tree** lets a node have any number of children. Any general tree can be
stored as a **binary tree** with the *left-child, right-sibling* rule, and converted back
without losing anything.

![General ↔ binary tree tab](screenshots/trees.png)

### Writing a tree

One parent per line, then its children in order:

```text
A->B,C,D
B->E,F
C->G
D->H,I,J
J->K
```

The first parent that is nobody's child is the root. Names can be letters or digits, and
a single name on its own line is a tree with one node.

The app reports structural mistakes in plain words: two roots, a cycle, a node with two
parents, a node listed as its own child, or the same parent on two lines.

### The conversion

In the binary tree:

- the **left** link (solid line) points to a node's **first child**;
- the **right** link (dashed line) points to its **next sibling**.

So `A`'s children `B, C, D` become a chain: `A` → left → `B` → right → `C` → right → `D`.
Reading the chain back gives the original children in the same order.

After every change the app converts the general tree to a binary tree, converts that back,
and checks the result matches. The line under the diagrams shows that check.

### Live checking, Paste and Fix

The definition is checked as you type. A broken definition turns the editor red and shows
the problem; if the app can repair it, a **Fix** button appears above the editor:

![A fixable tree definition](screenshots/tree-error.png)

![After pressing Fix](screenshots/tree-fixed.png)

What gets repaired:

| Mistake | Becomes |
|---|---|
| Arrows `→`, `=>`, `—>` | `->` |
| Children separated by spaces or `;` | `B->E,F` |
| Several parents on one line, e.g. `A->B,C; B->D` | one parent per line |
| The same parent on two lines, e.g. `D->H,I` and `D->J` | merged: `D->H,I,J` |
| Repeated or empty children, e.g. `A->B,,C,` | `A->B,C` |
| Bullets, numbering, quotes or ```` ``` ```` fences around pasted text | removed |

**Paste** replaces the definition with the clipboard and applies the same repairs, which
makes it easy to paste a tree from notes or a chat message:

![A pasted list, repaired](screenshots/tree-pasted.png)

Repairs never change which node is whose child, or the order of the children.

---

## Code map

| Package | What's in it |
|---|---|
| `dsa.rect` | Question 1: the `Piece`/`Cut` tree, expression parser and formatter (`RectExpression`), `Layout`, `Rotation`, `AsciiDrawing` (render and read), `Assembler`, `ExpressionRepair` |
| `dsa.trees` | Question 2: `GeneralNode`, `BinaryNode`, `TreeConverter`, `GeneralTreeFormat` (read and write), `GeneralTreeRepair` |
| `dsa.ui` | The Swing interface: `AppFrame`, the two workspaces, tree and layout views, theme, icons and widgets |
| `dsa.common` | `InputFormatException`, used by every parser for messages shown to the user |

The algorithms in `dsa.rect` and `dsa.trees` don't depend on the interface, and are
covered by the tests in `src/test/java` (`make test`). The images in this guide are made
by `make screenshots`, which drives the real app.
