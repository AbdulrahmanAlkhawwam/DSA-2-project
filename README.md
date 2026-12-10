# Tree Lab

[![CI](https://github.com/AbdulrahmanAlkhawwam/DSA-2-project/actions/workflows/ci.yml/badge.svg)](https://github.com/AbdulrahmanAlkhawwam/DSA-2-project/actions/workflows/ci.yml)

A small desktop app for two classic tree problems from a *Data Structures & Algorithms 2*
course: describing a cut-up rectangle as a binary tree, and converting a general tree into
a binary tree and back. Plain Java and Swing, no dependencies.

| Rectangle cutting | General ↔ binary tree |
|---|---|
| ![Rectangle cutting](docs/screenshots/rectangles.png) | ![General and binary tree](docs/screenshots/trees.png) |

## Features

> **New here?** [How it works](docs/HOW-IT-WORKS.md) walks through every feature with screenshots.

### 1 · Rectangle cutting

A rectangle cut into named pieces is written as an expression. `|` puts two parts side by
side and `-` stacks them:

```
(A[20,10] | (B[20,10] | C[30,10])) - (D[30,50] | (E[40,30] - F[40,20]))
```

From one expression the app shows:

- **Cutting tree.** The binary tree, with cuts as inner nodes and pieces as leaves.
- **Layout.** The pieces drawn to scale.
- **Text drawing.** The rectangle drawn with `-` and `|`, one character per unit. Drawings
  can be saved, and opened again to rebuild the tree.

The expression is checked as you type. If there's a mistake, the field turns red and a
short explanation appears below it. **Paste** and **Build** also fix common slips automatically: look-alike dashes
and bars, sizes written `A(20,10)` or `A[20x10]`, Arabic digits and commas, surrounding
quotes, a dangling operator at either end, and missing closing parentheses. When a fix is
possible, a **Fix** button appears, and the app always says what it changed.

You can also:

- **Rotate 90°.** Turns the whole picture a quarter turn clockwise by rewriting the tree.
- **Assemble pieces.** Checks whether a set of pieces, such as `A[20,10], B[20,10], …`, can
  form one rectangle using only straight cuts, with no gaps. If it can, the app builds the
  tree. Rotating pieces is optional.

### 2 · General ↔ binary tree

A general tree is typed one parent per line:

```
A->B,C,D
B->E,F
C->G
D->H,I,J
J->K
```

The app draws it next to its **left-child, right-sibling** binary tree. The left link
(solid) points to a node's first child, and the right link (dashed) points to its next
sibling. Each edit is converted both ways, and the app checks that converting back gives
the original tree. Mistakes such as two roots, a cycle, or a node with two parents are
reported in plain words.

The definition is checked as you type, the same way as expressions. **Paste** and **Fix**
correct common slips:
- other arrow styles (`→`, `=>`)
- children separated by spaces or `;`
- several parents on one line
- the same parent listed on two lines (the lines are merged)
- repeated or empty children
- list bullets, numbers, quotes or code fences around pasted text

## Getting started

You need **Java 21 or newer**.

The quickest way to try it: download `tree-lab.jar` from the
[latest release](https://github.com/AbdulrahmanAlkhawwam/DSA-2-project/releases/latest)
and run `java -jar tree-lab.jar`.

To build from source:

```bash
make run      # build and start the app
make test     # run the tests
make jar      # build build/tree-lab.jar, then: java -jar build/tree-lab.jar
```

Without `make` (for example on Windows):

```bash
javac --release 21 -d build/classes $(find src/main/java -name "*.java")
java -cp build/classes dsa.Main
```

In Windows `cmd`, collect the source list first:

```bat
dir /s /b src\main\java\*.java > sources.txt
javac --release 21 -d build\classes @sources.txt
java -cp build\classes dsa.Main
```

Run the app from the project root, so its *Open…* dialogs start in the `examples/` folder.
To use IntelliJ IDEA, open the folder as a project; the sources are already set up.

## Project layout

```
src/main/java/dsa/
├── Main.java              app entry point
├── rect/                  Question 1: rectangle trees
│   ├── RectNode, Piece, Cut, CutType   the tree model
│   ├── RectExpression     expression ↔ tree (parser and formatter)
│   ├── Layout             where each piece sits
│   ├── AsciiDrawing       tree ↔ text drawing
│   ├── Rotation           90° rotation
│   └── Assembler          can these pieces form one rectangle?
├── trees/                 Question 2: general and binary trees
│   ├── GeneralNode, BinaryNode
│   ├── GeneralTreeFormat  "A->B,C" text ↔ tree
│   └── TreeConverter      left-child, right-sibling conversion
├── common/                shared error type
└── ui/                    Swing interface
src/test/java/dsa/         tests (no test framework needed) and the screenshot tool
examples/                  sample expressions, drawings and trees
```

## File formats

| File | Example | Notes |
|---|---|---|
| Expression | `examples/expressions/sample-a.txt` | Names are one letter or digit; sizes are positive integers. Spaces are ignored. Without parentheses, operators group from the left. |
| Pieces | `examples/expressions/pieces.txt` | Pieces separated by commas, spaces or new lines. |
| Text drawing | `examples/drawings/sample-a.txt` | `W` characters wide and `H` lines tall. Each piece draws its top and left borders, with its name just inside the top-left corner. Every piece needs at least 3 units in each direction. |
| General tree | `examples/trees/sample.txt` | `parent->child,child`. The root is the only node with no parent. Blank lines and `#` comments are ignored. |

A piece smaller than the space next to it is stretched to fill that space, just as a
real cut through a sheet would produce.

Run `make screenshots` to regenerate the images above.

## License

[MIT](LICENSE) © 2026 Abdulrahman Alkhawwam
