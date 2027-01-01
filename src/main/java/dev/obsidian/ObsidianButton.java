package dev.obsidian;

import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.gui.renderer.packer.GuiTexture;
import meteordevelopment.meteorclient.gui.themes.meteor.MeteorWidget;
import meteordevelopment.meteorclient.gui.widgets.pressable.WButton;
import meteordevelopment.meteorclient.utils.render.color.Color;

/** Flacher, abgerundeter Button. */
public class ObsidianButton extends WButton implements MeteorWidget {
    private static final Color IDLE = new Color(44, 44, 55);
    private static final Color HOVER = new Color(62, 62, 78);

    private final Color background = new Color();
    private double hover;

    public ObsidianButton(String text, GuiTexture texture) {
        super(text, texture);
    }

    @Override
    protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
        hover = Draw.approach(hover, mouseOver, delta * 8);

        Draw.rounded(renderer, x, y, width, height, theme.scale(5),
            pressed ? theme().accentColor.get() : Draw.mix(background, IDLE, HOVER, hover));

        if (text != null) {
            renderer.text(text, x + width / 2 - textWidth / 2, y + pad(), theme().textColor.get(), false);
        } else {
            double size = theme.textHeight();
            renderer.quad(x + width / 2 - size / 2, y + pad(), size, size, texture, theme().textColor.get());
        }
    }
}
