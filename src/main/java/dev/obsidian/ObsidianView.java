package dev.obsidian;

import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.gui.themes.meteor.MeteorWidget;
import meteordevelopment.meteorclient.gui.widgets.containers.WView;
import meteordevelopment.meteorclient.utils.render.color.Color;

/**
 * Scroll-Container mit schlankem, rundem Thumb. Die Klickfläche (handleWidth) ist breiter als der
 * sichtbare Balken. Meteor reserviert links davon 2 x handleWidth, der Balken überdeckt also keinen Inhalt.
 */
public class ObsidianView extends WView implements MeteorWidget {
    private final Color thumb = new Color();
    private final Color track = new Color();
    private final Color idle = new Color();
    private final Color hovered = new Color();
    private double hover;

    /** Breite der Klick-/Zieh-Fläche. */
    @Override
    protected double handleWidth() {
        return theme.scale(8);
    }

    /** Mindesthöhe, damit der Thumb bei langem Inhalt greifbar bleibt, aber nie höher als der Viewport. */
    @Override
    protected double handleHeight() {
        double h = super.handleHeight();
        if (Double.isNaN(h) || Double.isInfinite(h)) return height;
        return Math.min(height, Math.max(theme.scale(20), h));
    }

    @Override
    protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
        hover = Draw.approach(hover, handleMouseOver || focused, delta * 10);

        // Nur anzeigen, wenn wirklich gescrollt werden kann
        if (!canScroll || !hasScrollBar || height <= 0) return;

        double hw = handleWidth();
        double hh = handleHeight();
        double hy = handleY();
        if (Double.isNaN(hy) || Double.isInfinite(hy)) return;

        double thumbWidth = Math.max(2, Math.min(theme.scale(4), hw));
        double thumbX = handleX() + (hw - thumbWidth) / 2;
        double h = Draw.ease(hover);

        Color bg = theme().backgroundColor.get();
        Color text = theme().textColor.get();

        // Track: nur bei Hover/Ziehen als sehr dezente Schiene sichtbar
        if (h > 0) {
            Draw.solid(track, bg, 0.10);
            track.a = (int) (track.a * 0.6 * h);
            Draw.rounded(renderer, thumbX, y, thumbWidth, height, thumbWidth / 2, track);
        }

        // Thumb: gedämpft, bei Hover heller, beim Ziehen Akzentfarbe
        Draw.shade(idle, text, -0.6);
        Draw.shade(hovered, text, -0.3);
        idle.a = 255;
        hovered.a = 255;

        Color color = focused ? theme().accentColor.get() : Draw.mix(thumb, idle, hovered, h);
        double thumbY = Math.max(y, Math.min(hy, y + height - hh));
        Draw.rounded(renderer, thumbX, thumbY, thumbWidth, hh, thumbWidth / 2, color);
    }
}
