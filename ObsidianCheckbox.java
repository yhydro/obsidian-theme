package dev.obsidian;

import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.gui.themes.meteor.MeteorWidget;
import meteordevelopment.meteorclient.gui.widgets.pressable.WCheckbox;
import meteordevelopment.meteorclient.utils.render.color.Color;

/** Ja/Nein-Einstellungen als gleitender Schalter. */
public class ObsidianCheckbox extends WCheckbox implements MeteorWidget {
    private static final Color TRACK = new Color(52, 52, 62);
    private static final Color KNOB_OFF = new Color(130, 130, 140);

    private final Color knob = new Color();
    private double progress;

    public ObsidianCheckbox(boolean checked) {
        super(checked);
        progress = checked ? 1 : 0;
    }

    @Override
    protected void onCalculateSize() {
        width = pad() + theme.textHeight() * 1.6 + pad();
        height = pad() + theme.textHeight() + pad();
    }

    @Override
    protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
        progress = Draw.approach(progress, checked, delta * 7);
        double t = Draw.ease(progress);

        double w = theme.textHeight() * 1.6;
        double h = theme.textHeight() * 0.85;

        Draw.toggle(renderer, x + (width - w) / 2, y + (height - h) / 2, w, h, t,
            TRACK, Draw.mix(knob, KNOB_OFF, theme().checkboxColor.get(), t));
    }
}
