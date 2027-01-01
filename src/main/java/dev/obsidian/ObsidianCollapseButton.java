package dev.obsidian;

import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.gui.themes.meteor.MeteorWidget;
import meteordevelopment.meteorclient.gui.widgets.pressable.WTriangle;
import meteordevelopment.meteorclient.utils.render.color.Color;

/** "-" wenn offen, "+" wenn eingeklappt. Mit weichem Hover-Hintergrund und Pressed-Zustand. */
public class ObsidianCollapseButton extends WTriangle implements MeteorWidget {
    private final Color fill = new Color();
    private final Color hoverColor = new Color();
    private double hover;

    @Override
    protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
        hover = Draw.approach(hover, mouseOver, delta * 8);

        // Runder Hintergrund nur bei Hover oder Klick
        Color base = pressed ? theme().accentColor.get() : Draw.solid(hoverColor, theme().backgroundColor.get(), 0.22);
        double strength = pressed ? 1 : Draw.ease(hover);

        if (strength > 0) {
            fill.r = base.r;
            fill.g = base.g;
            fill.b = base.b;
            fill.a = (int) (base.a * strength);
            Draw.rounded(renderer, x, y, width, height, theme.scale(4), fill);
        }

        double line = theme.scale(2);
        double size = width * 0.6;
        double left = x + (width - size) / 2;
        double top = y + (height - size) / 2;

        renderer.quad(left, y + (height - line) / 2, size, line, theme().textColor.get());
        if (rotation < -45) renderer.quad(x + (width - line) / 2, top, line, size, theme().textColor.get());
    }
}
