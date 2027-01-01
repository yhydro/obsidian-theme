package dev.obsidian;

import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.gui.themes.meteor.MeteorWidget;
import meteordevelopment.meteorclient.gui.widgets.input.WSlider;
import meteordevelopment.meteorclient.utils.render.color.Color;

/** Runde Leiste mit runder Kugel. Der ganze Track reagiert auf Hover und Ziehen. */
public class ObsidianSlider extends WSlider implements MeteorWidget {
    private final Color rightColor = new Color();
    private final Color leftColor = new Color();
    private double hover;

    public ObsidianSlider(double value, double min, double max) {
        super(value, min, max);
    }

    @Override
    protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
        hover = Draw.approach(hover, mouseOver || dragging, delta * 8);
        double h = Draw.ease(hover);

        double valueWidth = valueWidth();
        double size = handleSize();
        double line = theme.scale(5);
        double left = x + size / 2;
        double top = y + (height - line) / 2;

        Draw.shade(rightColor, theme().sliderRight.get(), 0.18 * h + (dragging ? 0.10 : 0));
        Draw.shade(leftColor, theme().sliderLeft.get(), 0.12 * h + (dragging ? 0.08 : 0));

        Draw.rounded(renderer, left, top, width - size, line, line / 2, rightColor);
        if (valueWidth > 0) Draw.rounded(renderer, left, top, valueWidth, line, line / 2, leftColor);

        renderer.quad(x + valueWidth, y + (height - size) / 2, size, size, GuiRenderer.CIRCLE,
            theme().sliderHandle.get(dragging, handleMouseOver));
    }
}
