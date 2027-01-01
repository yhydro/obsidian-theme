package dev.obsidian;

import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.gui.renderer.packer.GuiTexture;
import meteordevelopment.meteorclient.gui.themes.meteor.MeteorWidget;
import meteordevelopment.meteorclient.gui.widgets.pressable.WButton;
import meteordevelopment.meteorclient.utils.render.color.Color;

/** Flacher, abgerundeter Button. Farben leiten sich vom Hintergrund des Themes ab. (WButton kennt keinen Disabled-Zustand.) */
public class ObsidianButton extends WButton implements MeteorWidget {
    private final Color idle = new Color();
    private final Color hovered = new Color();
    private final Color background = new Color();
    private double hover;

    public ObsidianButton(String text, GuiTexture texture) {
        super(text, texture);
    }

    @Override
    protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
        hover = Draw.approach(hover, mouseOver, delta * 8);

        Color bg = theme().backgroundColor.get();
        Draw.solid(idle, bg, 0.10);
        Draw.solid(hovered, bg, 0.20);

        Draw.rounded(renderer, x, y, width, height, theme.scale(5),
            pressed ? theme().accentColor.get() : Draw.mix(background, idle, hovered, Draw.ease(hover)));

        if (text != null) {
            renderer.text(text, x + width / 2 - textWidth / 2, y + pad(), theme().textColor.get(), false);
        } else {
            double size = theme.textHeight();
            renderer.quad(x + width / 2 - size / 2, y + pad(), size, size, texture, theme().textColor.get());
        }
    }
}
