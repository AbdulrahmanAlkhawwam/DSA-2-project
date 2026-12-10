package dsa;

import dsa.ui.AppFrame;
import dsa.ui.RectangleWorkspace;
import dsa.ui.Theme;
import dsa.ui.TreeWorkspace;

import javax.imageio.ImageIO;
import javax.swing.AbstractButton;
import javax.swing.JComponent;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * Renders the app in several states to PNG files for the README and docs/HOW-IT-WORKS.md.
 * It drives the real interface (types into fields, clicks buttons) and waits between steps
 * so the live checks run as they would for a person. Needs a display, and replaces the
 * clipboard contents.
 *
 * <p>Usage: {@code Screenshots [output dir]}
 */
public final class Screenshots {

    private static final int WIDTH = 1380;
    private static final int HEIGHT = 840;
    /** Height of a crop that shows only the header and the expression card. */
    private static final int INPUT_CROP = 300;

    private static AppFrame frame;
    private static File dir;

    private Screenshots() {
    }

    public static void main(String[] args) throws Exception {
        dir = new File(args.length > 0 ? args[0] : "docs/screenshots");
        if (!dir.isDirectory() && !dir.mkdirs()) {
            throw new IllegalStateException("Cannot create " + dir);
        }
        onEdt(() -> {
            Theme.install();
            frame = new AppFrame();
            frame.setSize(WIDTH, HEIGHT);
            frame.addNotify();
        });

        // 1 · Rectangle cutting
        capture("rectangles.png", 0);
        onEdt(() -> click(rectangles(), "Rotate 90°"));
        capture("rectangles-rotated.png", 0);
        onEdt(() -> {
            for (int i = 0; i < 3; i++) {
                click(rectangles(), "Rotate 90°");
            }
        });

        onEdt(() -> find(rectangles(), JTextField.class, null).setText("(A(20,10) | B[20x10]) – C[40,10]"));
        settle();
        capture("expression-error.png", INPUT_CROP);
        onEdt(() -> click(rectangles(), "Fix"));
        capture("expression-fixed.png", INPUT_CROP);

        onEdt(() -> find(rectangles(), JTextField.class, null).setText("A[3,3] | B["));
        settle();
        capture("expression-invalid.png", INPUT_CROP);

        onEdt(() -> find(rectangles(), JTextField.class, null)
                .setText("(A[30,20] | B[20,20]) - (C[10,15] | D[20,15])"));
        settle();
        capture("rectangles-stretched.png", 0);

        // 2 · General ↔ binary tree
        onEdt(() -> frame.showTab(AppFrame.TREES));
        onEdt(() -> click(trees(), "Sample"));
        capture("trees.png", 0);
        onEdt(() -> find(trees(), JTextArea.class, null).setText("A → B, C, D\nB => E F\nD->H; I\nD->J"));
        settle();
        capture("tree-error.png", 0);
        onEdt(() -> click(trees(), "Fix"));
        capture("tree-fixed.png", 0);
        onEdt(() -> Toolkit.getDefaultToolkit().getSystemClipboard().setContents(
                new StringSelection("```\n- Root->Left;Mid Right\n- Left->L1,L2\n- Right->R1\n```"), null));
        onEdt(() -> click(trees(), "Paste"));
        capture("tree-pasted.png", 0);
        onEdt(() -> click(trees(), "Sample"));
        onEdt(() -> frame.showTab(AppFrame.RECTANGLES));

        onEdt(frame::dispose);
        System.exit(0);
    }

    private interface Step {
        void run() throws Exception;
    }

    private static void onEdt(Step step) throws Exception {
        Exception[] failure = new Exception[1];
        SwingUtilities.invokeAndWait(() -> {
            try {
                step.run();
            } catch (Exception e) {
                failure[0] = e;
            }
        });
        if (failure[0] != null) {
            throw failure[0];
        }
    }

    /** Lets the debounced live checks fire. */
    private static void settle() throws InterruptedException {
        Thread.sleep(800);
    }

    private static void capture(String name, int cropHeight) throws Exception {
        onEdt(() -> {
            JComponent content = (JComponent) frame.getContentPane();
            content.setSize(WIDTH, HEIGHT - frame.getInsets().top - frame.getInsets().bottom);
            layout(content);
            int height = cropHeight > 0 ? cropHeight : content.getHeight();
            BufferedImage image = new BufferedImage(content.getWidth(), height, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = image.createGraphics();
            content.printAll(g);
            g.dispose();
            File file = new File(dir, name);
            ImageIO.write(image, "png", file);
            System.out.println("wrote " + file);
        });
    }

    private static void layout(Component c) {
        c.doLayout();
        if (c instanceof Container container) {
            for (Component child : container.getComponents()) {
                layout(child);
            }
        }
    }

    private static Container rectangles() {
        return find(frame.getContentPane(), RectangleWorkspace.class, null);
    }

    private static Container trees() {
        return find(frame.getContentPane(), TreeWorkspace.class, null);
    }

    private static void click(Container in, String text) {
        AbstractButton button = find(in, AbstractButton.class, text);
        if (button == null) {
            throw new IllegalStateException("No visible button '" + text + "'");
        }
        button.doClick();
    }

    private static <T extends Component> T find(Container container, Class<T> type, String text) {
        for (Component child : container.getComponents()) {
            if (type.isInstance(child)
                    && (text == null || (child.isVisible() && child instanceof AbstractButton b && text.equals(b.getText())))) {
                return type.cast(child);
            }
            if (child instanceof Container inner) {
                T found = find(inner, type, text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
