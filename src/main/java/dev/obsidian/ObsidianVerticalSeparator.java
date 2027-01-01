package dev.obsidian;

import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.gui.themes.meteor.MeteorWidget;
import meteordevelopment.meteorclient.gui.widgets.WVerticalSeparator;
import meteordevelopment.meteorclient.utils.render.color.Color;

/** Dünne senkrechte Trennlinie in der gleichen Farbe wie die waagrechte. */
public class ObsidianVerticalSeparator extends WVerticalSeparator implements MeteorWidget {
    private final Color line = new Color();

    @Override
    protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
        Draw.solid(line, theme().backgroundColor.get(), 0.22);

        double thickness = Math.max(1, Math.round(theme.scale(1)));
        double inset = Math.min(theme.scale(2), height / 4);

        renderer.quad(x + Math.round((width - thickness) / 2.0), y + inset, thickness, Math.max(0, height - inset * 2), line);
    }
}
