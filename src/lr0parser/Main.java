package lr0parser;

import lr0parser.gui.MainWindow;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Use system look and feel if available, fallback to cross-platform
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        // Improve rendering on high-DPI screens
        System.setProperty("sun.java2d.uiScale", "1.0");

        SwingUtilities.invokeLater(() -> new MainWindow());
    }
}
