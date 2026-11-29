package com.aigooz.encyclopediaapp.chart;

import android.graphics.Color;

/** Shared WCAG contrast helpers for native Canvas charts. */
final class ChartContrast {
    private static final double TARGET_CONTRAST = 4.5d;

    private ChartContrast() {
    }

    static int textColor(int background) {
        double black = contrastRatio(background, Color.BLACK);
        double white = contrastRatio(background, Color.WHITE);
        if (black >= TARGET_CONTRAST && black >= white) return Color.BLACK;
        if (white >= TARGET_CONTRAST) return Color.WHITE;
        return black >= white ? Color.BLACK : Color.WHITE;
    }

    /*
     * Treemap labels cross a vertical gradient, so one text color must remain
     * readable at both ends. Prefer an option that clears 4.5:1 at both ends;
     * otherwise use the option with the better worst-case contrast.
     */
    static int gradientTextColor(int start, int end) {
        double blackWorst = Math.min(
                contrastRatio(start, Color.BLACK),
                contrastRatio(end, Color.BLACK));
        double whiteWorst = Math.min(
                contrastRatio(start, Color.WHITE),
                contrastRatio(end, Color.WHITE));
        if (blackWorst >= TARGET_CONTRAST && blackWorst >= whiteWorst) return Color.BLACK;
        if (whiteWorst >= TARGET_CONTRAST) return Color.WHITE;
        return blackWorst >= whiteWorst ? Color.BLACK : Color.WHITE;
    }

    static double contrastRatio(int first, int second) {
        double lighter = Math.max(luminance(first), luminance(second));
        double darker = Math.min(luminance(first), luminance(second));
        return (lighter + 0.05d) / (darker + 0.05d);
    }

    static double luminance(int color) {
        double red = linear(Color.red(color) / 255d);
        double green = linear(Color.green(color) / 255d);
        double blue = linear(Color.blue(color) / 255d);
        return 0.2126d * red + 0.7152d * green + 0.0722d * blue;
    }

    private static double linear(double channel) {
        return channel <= 0.03928d ? channel / 12.92d
                : Math.pow((channel + 0.055d) / 1.055d, 2.4d);
    }
}
