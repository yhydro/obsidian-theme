package dev.obsidian;

import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.gui.themes.meteor.MeteorWidget;
import meteordevelopment.meteorclient.gui.widgets.containers.WWindow;
import meteordevelopment.meteorclient.gui.widgets.pressable.WTriangle;
import meteordevelopment.meteorclient.utils.render.color.Color;

/**
 * "-" wenn offen, "+" wenn eingeklappt.
 * Im Fenster-Header im Ruhezustand ausgeblendet und nur beim Hovern über den Header dezent sichtbar.
 */
public class ObsidianCollapseButton extends WTriangle implements MeteorWidget {
    private final Color fill = new Color();
    private final Color hoverColor = new Color();
    private final Color iconColor = new Color();
    private double hover;
    private double visibility;

    @Override
    protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
        boolean inWindowHeader = parent != null && parent.parent instanceof WWindow;
        boolean show = !inWindowHeader || parent.mouseOver || mouseOver || pressed;

        visibility = inWindowHeader ? Draw.approach(visibility, show, delta * 9) : 1.0;
        hover = Draw.approach(hover, mouseOver, delta * 10);

        if (visibility <= 0.001) return;

        double v = Draw.ease(visibility);
        double h = Draw.ease(hover);

        Color bg = theme().backgroundColor.get();
        Color base = pressed ? theme().accentColor.get() : Draw.solid(hoverColor, bg, 0.16);
        double pillStrength = (pressed ? 0.85 : 0.65 * h) * v;

        if (pillStrength > 0.001) {
            fill.r = base.r;
            fill.g = base.g;
            fill.b = base.b;
            fill.a = (int) (base.a * pillStrength);
            Draw.rounded(renderer, x, y, width, height, theme.scale(3.5), fill);
        }

        Color text = theme().textColor.get();
        double iconOpacity = inWindowHeader ? (0.45 + 0.45 * h) * v : (0.65 + 0.35 * h);
        iconColor.r = text.r;
        iconColor.g = text.g;
        iconColor.b = text.b;
        iconColor.a = (int) Math.clamp(text.a * iconOpacity, 0, 255);

        double line = Math.max(1.0, Math.round(theme.scale(1.5)));
        double size = Math.max(4.0, Math.round(width * 0.56));
        double left = x + (width - size) / 2.0;
        double top = y + (height - size) / 2.0;

        renderer.quad(left, y + (height - line) / 2.0, size, line, iconColor);
        if (rotation < -45) renderer.quad(x + (width - line) / 2.0, top, line, size, iconColor);
    }
}
