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

    /**
     * Gefüllte Fläche mit Rahmen der Stärke border. Rahmen und Füllung sollten deckend sein,
     * weil die Füllung über den Rahmen gelegt wird.
     */
    static void outlined(GuiRenderer renderer, double x, double y, double w, double h, double radius,
                         boolean top, boolean bottom, double border, Color borderColor, Color fill) {
        rounded(renderer, x, y, w, h, radius, top, bottom, borderColor);

        double iw = w - border * 2;
        double ih = h - border * 2;
        if (iw <= 0 || ih <= 0) return;

        rounded(renderer, x + border, y + border, iw, ih, Math.max(0, radius - border), top, bottom, fill);
    }

    static void outlined(GuiRenderer renderer, double x, double y, double w, double h, double radius,
                         double border, Color borderColor, Color fill) {
        outlined(renderer, x, y, w, h, radius, true, true, border, borderColor, fill);
    }

    /**
     * Kapsel-Schalter: progress = 0 (OFF, Knopf eindeutig links) bis 1 (ON, Knopf eindeutig rechts).
     * Ca. 2 px Innenabstand rund um den Knopf, bei kleiner Track-Höhe sauber geclampt.
     */
    static void toggle(GuiRenderer renderer, double x, double y, double w, double h, double progress,
                       Color track, Color trackBorder, Color knob) {
        double p = Math.clamp(progress, 0.0, 1.0);
        double width = Math.max(w, h);
        double radius = h / 2.0;

        if (trackBorder != null) {
            double bw = Math.max(1.0, Math.round(h * 0.08));
            outlined(renderer, x, y, width, h, radius, bw, trackBorder, track);
        } else {
            rounded(renderer, x, y, width, h, radius, track);
        }

        double maxInset = Math.max(0.5, h * 0.25);
        double inset = Math.clamp(Math.round(h * 0.17), Math.min(1.0, maxInset), maxInset);
        double size = Math.max(2.0, h - inset * 2.0);

        double leftX = x + inset;
        double rightX = Math.max(leftX, x + width - inset - size);
        double knobX = lerp(leftX, rightX, p);

        renderer.quad(knobX, y + (h - size) / 2.0, size, size, GuiRenderer.CIRCLE, knob);
    }

    static void toggle(GuiRenderer renderer, double x, double y, double w, double h, double progress,
                       Color track, Color knob) {
        toggle(renderer, x, y, w, h, progress, track, null, knob);
    }

    /** Gedämpfter Akzentton für den eingeschalteten Schalter-Track (~#2C5170 bei Standard-Cyan). */
    static Color toggleTrackOn(Color out, Color background, Color accent) {
        out.r = (int) Math.clamp(background.r * 0.45 + accent.r * 0.38, 0, 255);
        out.g = (int) Math.clamp(background.g * 0.45 + accent.g * 0.38, 0, 255);
        out.b = (int) Math.clamp(background.b * 0.45 + accent.b * 0.38, 0, 255);
        out.a = 255;
        return out;
    }

    /** Bewegt value gleichmäßig Richtung 0 oder 1. */
    static double approach(double value, boolean on, double step) {
        return Math.clamp(value + (on ? step : -step), 0, 1);
    }

    /** Weicher Verlauf (langsam, schnell, langsam). */
    static double ease(double t) {
        return t * t * (3 - 2 * t);
    }

    static double lerp(double from, double to, double t) {
        return from + (to - from) * t;
    }

    static Color mix(Color out, Color from, Color to, double t) {
        out.r = (int) (from.r + (to.r - from.r) * t);
        out.g = (int) (from.g + (to.g - from.g) * t);
        out.b = (int) (from.b + (to.b - from.b) * t);
        out.a = (int) (from.a + (to.a - from.a) * t);
        return out;
    }

    /** Heller (t > 0) oder dunkler (t < 0) als base, Alpha bleibt erhalten. */
    static Color shade(Color out, Color base, double t) {
        if (t >= 0) {
            out.r = (int) (base.r + (255 - base.r) * t);
            out.g = (int) (base.g + (255 - base.g) * t);
            out.b = (int) (base.b + (255 - base.b) * t);
        } else {
            double k = 1 + t;
            out.r = (int) (base.r * k);
            out.g = (int) (base.g * k);
            out.b = (int) (base.b * k);
        }
        out.a = base.a;
        return out;
    }

    /** Wie shade, aber voll deckend. Für Flächen, die auf dem Fensterhintergrund liegen. */
    static Color solid(Color out, Color base, double t) {
        shade(out, base, t);
        out.a = 255;
        return out;
    }
}
