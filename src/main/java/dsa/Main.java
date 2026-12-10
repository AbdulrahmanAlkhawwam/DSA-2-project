package dsa;

import dsa.ui.AppFrame;
import dsa.ui.Theme;

import javax.swing.SwingUtilities;

/** Starts Tree Lab. Pass {@code --trees} to open on the general/binary tree tab. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        boolean trees = args.length > 0 && args[0].equals("--trees");
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            AppFrame frame = new AppFrame();
            if (trees) {
                frame.showTab(AppFrame.TREES);
            }
            frame.setVisible(true);
        });
    }
}
