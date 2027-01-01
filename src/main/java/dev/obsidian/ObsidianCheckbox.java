package dev.obsidian;

import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.gui.themes.meteor.MeteorWidget;
import meteordevelopment.meteorclient.gui.widgets.pressable.WCheckbox;
import meteordevelopment.meteorclient.utils.render.color.Color;

/** Ja/Nein-Einstellungen als gleitender Schalter mit Hover- und Pressed-Zustand. */
public class ObsidianCheckbox extends WCheckbox implements MeteorWidget {
    private final Color trackIdle = new Color();
    private final Color trackHover = new Color();
    private final Color trackPressed = new Color();
    private final Color track = new Color();
    private final Color knobOff = new Color();
    private final Color knob = new Color();
    private double progress;
    private double hover;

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
        hover = Draw.approach(hover, mouseOver, delta * 8);
        double t = Draw.ease(progress);

        Color bg = theme().backgroundColor.get();
        Draw.solid(trackIdle, bg, 0.16);
        Draw.solid(trackHover, bg, 0.26);
        Draw.solid(trackPressed, bg, 0.34);
        Draw.shade(knobOff, theme().textColor.get(), -0.45);

        Color trackColor = pressed ? trackPressed : Draw.mix(track, trackIdle, trackHover, Draw.ease(hover));

        double w = theme.textHeight() * 1.6;
        double h = theme.textHeight() * 0.85;

        Draw.toggle(renderer, x + (width - w) / 2, y + (height - h) / 2, w, h, t,
            trackColor, Draw.mix(knob, knobOff, theme().checkboxColor.get(), t));
    }
}
