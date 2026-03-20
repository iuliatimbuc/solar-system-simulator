package ui;

import java.awt.*;

public final class Theme {

    private Theme() {}

    public static final Color BG = new Color(0x05, 0x08, 0x10);
    public static final Color SURFACE = new Color(0x0C, 0x12, 0x20);
    public static final Color SURFACE2 = new Color(0x11, 0x19, 0x27);
    public static final Color BORDER  = new Color(0x1E, 0x2D, 0x45);

    public static final Color ACCENT  = new Color(0x00, 0xD4, 0xFF);
    public static final Color ACCENT2 = new Color(0xFF, 0x6B, 0x35);
    public static final Color ACCENT3 = new Color(0x7C, 0x3A, 0xED);
    public static final Color WARNING  = new Color(0xF5, 0x9E, 0x0B);

    public static final Color TEXT     = new Color(0xE2, 0xEA, 0xF5);
    public static final Color MUTED    = new Color(0x6B, 0x7E, 0x9A);

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD,  22);
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD,  13);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 12);
    public static final Font FONT_MONO_SM = new Font("Consolas", Font.PLAIN, 11);
    public static final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD,  11);

    public static final int PAD = 16;

    public static Color accentAlpha(int alpha) {
        return new Color(ACCENT.getRed(), ACCENT.getGreen(), ACCENT.getBlue(), alpha);
    }

    public static GradientPaint headerGradient(int width) {
        return new GradientPaint(0, 0, ACCENT, width, 0, ACCENT3);
    }
}
