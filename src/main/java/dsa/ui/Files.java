package dsa.ui;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.FileDialog;
import java.awt.Frame;
import java.awt.Window;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

/**
 * Open and save dialogs for the plain-text files the app reads and writes.
 *
 * <p>Uses {@link FileDialog}, so each system shows its own file dialog (GTK on Linux,
 * Explorer on Windows, Finder on macOS) instead of Swing's built-in one.
 */
final class Files {

    private Files() {
    }

    /** Asks for a file to open and returns its text, or {@code null} if the user cancelled. */
    static String open(Component parent, String title, String examplesFolder) {
        File file = choose(parent, title, examplesFolder, null, FileDialog.LOAD);
        if (file == null) {
            return null;
        }
        try {
            return java.nio.file.Files.readString(file.toPath(), StandardCharsets.UTF_8);
        } catch (IOException | RuntimeException e) {
            error(parent, "Could not read " + file.getName() + ": " + e.getMessage());
            return null;
        }
    }

    /**
     * Asks where to save {@code text}; returns the chosen file's name, or {@code null} if cancelled.
     * The system dialog asks before replacing an existing file.
     */
    static String save(Component parent, String title, String examplesFolder, String suggestedName, String text) {
        File file = choose(parent, title, examplesFolder, suggestedName, FileDialog.SAVE);
        if (file == null) {
            return null;
        }
        try {
            java.nio.file.Files.writeString(file.toPath(), text, StandardCharsets.UTF_8);
            return file.getName();
        } catch (IOException e) {
            error(parent, "Could not save " + file.getName() + ": " + e.getMessage());
            return null;
        }
    }

    private static File choose(Component parent, String title, String examplesFolder, String suggestedName, int mode) {
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        FileDialog dialog = owner instanceof Dialog d ? new FileDialog(d, title, mode)
                : new FileDialog(owner instanceof Frame f ? f : null, title, mode);

        Path examples = Path.of("examples", examplesFolder);
        File start = java.nio.file.Files.isDirectory(examples) ? examples.toFile() : new File(System.getProperty("user.dir"));
        dialog.setDirectory(start.getAbsolutePath());
        if (suggestedName != null) {
            dialog.setFile(suggestedName);
        } else {
            // Linux and macOS honour the filter; Windows uses the "*.txt" pattern instead.
            dialog.setFilenameFilter((dir, name) -> name.toLowerCase().endsWith(".txt") || new File(dir, name).isDirectory());
            if (System.getProperty("os.name", "").toLowerCase().startsWith("windows")) {
                dialog.setFile("*.txt");
            }
        }
        dialog.setVisible(true);

        String name = dialog.getFile();
        if (name == null) {
            return null;
        }
        return new File(dialog.getDirectory(), name);
    }

    static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Something went wrong", JOptionPane.ERROR_MESSAGE);
    }
}
