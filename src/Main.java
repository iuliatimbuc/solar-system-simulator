import ui.MainWindow;

import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        UIManager.put("Panel.background", new Color(0x05, 0x08, 0x10));
        UIManager.put("OptionPane.background", new Color(0x0C, 0x12, 0x20));
        UIManager.put("OptionPane.messageForeground",new Color(0xE2, 0xEA, 0xF5));
        UIManager.put("Button.background", new Color(0x11, 0x19, 0x27));
        UIManager.put("Button.foreground", new Color(0xE2, 0xEA, 0xF5));
        UIManager.put("ComboBox.background", new Color(0x11, 0x19, 0x27));
        UIManager.put("ComboBox.foreground",new Color(0xE2, 0xEA, 0xF5));
        UIManager.put("ComboBox.selectionBackground",new Color(0x00, 0xD4, 0xFF));
        UIManager.put("ComboBox.selectionForeground",new Color(0x05, 0x08, 0x10));
        UIManager.put("List.background",new Color(0x11, 0x19, 0x27));
        UIManager.put("List.foreground", new Color(0xE2, 0xEA, 0xF5));
        UIManager.put("ScrollBar.background",new Color(0x0C, 0x12, 0x20));
        UIManager.put("ScrollBar.thumb", new Color(0x1E, 0x2D, 0x45));
        UIManager.put("ScrollBar.track", new Color(0x11, 0x19, 0x27));
        UIManager.put("TabbedPane.background", new Color(0x0C, 0x12, 0x20));
        UIManager.put("TabbedPane.foreground", new Color(0xE2, 0xEA, 0xF5));
        UIManager.put("TabbedPane.selected", new Color(0x05, 0x08, 0x10));
        UIManager.put("TabbedPane.tabAreaBackground",new Color(0x0C, 0x12, 0x20));
        UIManager.put("TextField.background", new Color(0x11, 0x19, 0x27));
        UIManager.put("TextField.foreground", new Color(0xE2, 0xEA, 0xF5));
        UIManager.put("TextField.caretForeground", new Color(0x00, 0xD4, 0xFF));
        UIManager.put("Table.background",new Color(0x11, 0x19, 0x27));
        UIManager.put("Table.foreground",new Color(0xE2, 0xEA, 0xF5));
        UIManager.put("Table.gridColor", new Color(0x1E, 0x2D, 0x45));
        UIManager.put("TableHeader.background", new Color(0x0C, 0x12, 0x20));
        UIManager.put("TableHeader.foreground", new Color(0x6B, 0x7E, 0x9A));

        SwingUtilities.invokeLater(() -> new MainWindow().setVisible(true));
    }
}
