package dev.obsidian;

import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.utils.render.color.Color;

/** Zeichenhelfer für runde Ecken, Schalter und Farbübergänge. */
final class Draw {
    private Draw() {
    }

    /** Rechteck mit runden Ecken oben und/oder unten. Nichts überlappt, also auch bei Transparenz sauber. */
    static void rounded(GuiRenderer renderer, double x, double y, double w, double h, double radius,
                        boolean top, boolean bottom, Color color) {
        int r = (int) Math.round(Math.min(radius, Math.min(w, h) / 2));
        int topRows = top ? r : 0;
        int bottomRows = bottom ? r : 0;

        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            double inset = r - Math.sqrt(r * r - dy * dy);

            if (top) renderer.quad(x + inset, y + i, w - inset * 2, 1, color);
            if (bottom) renderer.quad(x + inset, y + h - i - 1, w - inset * 2, 1, color);
        }

        renderer.quad(x, y + topRows, w, h - topRows - bottomRows, color);
    }

    static void rounded(GuiRenderer renderer, double x, double y, double w, double h, double radius, Color color) {
        rounded(renderer, x, y, w, h, radius, true, true, color);
    }

    /** Schalter, progress läuft von 0 (aus) bis 1 (an). */
    static void toggle(GuiRenderer renderer, double x, double y, double w, double h, double progress,
                       Color track, Color knob) {
        rounded(renderer, x, y, w, h, h / 2, track);
        renderer.quad(x + (w - h) * progress, y, h, h, GuiRenderer.CIRCLE, knob);
    }

    /** Bewegt value gleichmäßig Richtung 0 oder 1. */
    static double approach(double value, boolean on, double step) {
        return Math.clamp(value + (on ? step : -step), 0, 1);
    }

    /** Weicher Verlauf (langsam, schnell, langsam). */
    static double ease(double t) {
        return t * t * (3 - 2 * t);
    }

    static Color mix(Color out, Color from, Color to, double t) {
        out.r = (int) (from.r + (to.r - from.r) * t);
        out.g = (int) (from.g + (to.g - from.g) * t);
        out.b = (int) (from.b + (to.b - from.b) * t);
        out.a = (int) (from.a + (to.a - from.a) * t);
        return out;
    }
}
