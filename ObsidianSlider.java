package dev.obsidian;

import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.gui.themes.meteor.MeteorWidget;
import meteordevelopment.meteorclient.gui.widgets.input.WSlider;

/** Runde Leiste mit runder Kugel. */
public class ObsidianSlider extends WSlider implements MeteorWidget {
    public ObsidianSlider(double value, double min, double max) {
        super(value, min, max);
    }

    @Override
    protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
        double valueWidth = valueWidth();
        double size = handleSize();
        double line = theme.scale(5);
        double left = x + size / 2;
        double top = y + (height - line) / 2;

        Draw.rounded(renderer, left, top, width - size, line, line / 2, theme().sliderRight.get());
        if (valueWidth > 0) Draw.rounded(renderer, left, top, valueWidth, line, line / 2, theme().sliderLeft.get());

        renderer.quad(x + valueWidth, y + (height - size) / 2, size, size, GuiRenderer.CIRCLE,
            theme().sliderHandle.get(dragging, handleMouseOver));
    }
}
