package dev.obsidian;

import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.gui.themes.meteor.MeteorWidget;
import meteordevelopment.meteorclient.gui.widgets.pressable.WTriangle;

/** "-" wenn offen, "+" wenn eingeklappt. */
public class ObsidianCollapseButton extends WTriangle implements MeteorWidget {
    @Override
    protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
        double line = theme.scale(2);
        double size = width * 0.6;
        double left = x + (width - size) / 2;
        double top = y + (height - size) / 2;

        renderer.quad(left, y + (height - line) / 2, size, line, theme().textColor.get());
        if (rotation < -45) renderer.quad(x + (width - line) / 2, top, line, size, theme().textColor.get());
    }
}
