package dev.obsidian;

import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.gui.themes.meteor.MeteorWidget;
import meteordevelopment.meteorclient.gui.widgets.pressable.WCheckbox;
import meteordevelopment.meteorclient.utils.render.color.Color;

/** Ja/Nein-Einstellungen als Kapsel-Schalter: OFF = Knopf links, ON = stahlblauer Track mit weißem Knopf rechts. */
public class ObsidianCheckbox extends WCheckbox implements MeteorWidget {
    private final Color trackOff = new Color();
    private final Color trackOn = new Color();
    private final Color trackBase = new Color();
    private final Color track = new Color();
    private final Color borderOff = new Color();
    private final Color borderOn = new Color();
    private final Color border = new Color();
    private final Color knobOff = new Color();
    private final Color knobOn = new Color();
    private final Color knob = new Color();
    private double progress;
    private double hover;

    public ObsidianCheckbox(boolean checked) {
        super(checked);
        progress = checked ? 1 : 0;
    }

    private double toggleHeight() {
        return Math.max(6, Math.round(theme.textHeight() * 0.86));
    }

    private double toggleWidth() {
        return Math.round(toggleHeight() * 1.95);
    }

    @Override
    protected void onCalculateSize() {
        width = pad() + toggleWidth() + pad();
        height = pad() + theme.textHeight() + pad();
    }

    @Override
    protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
        progress = Draw.approach(progress, checked, delta * 7);
        hover = Draw.approach(hover, mouseOver, delta * 8);
        double t = Draw.ease(progress);
        double hp = Draw.ease(hover);

        Color bg = theme().backgroundColor.get();
        Color text = theme().textColor.get();
        Color active = theme().checkboxColor.get();

        // OFF: dunkler Kapsel-Track (~#303036) mit dezentem Rahmen, grauer Knopf links (~#6E7075)
        // ON: gedämpft stahlblauer Track (~#2C5170), weißer Knopf rechts (#FFFFFF)
        Draw.solid(trackOff, bg, 0.095);
        Draw.toggleTrackOn(trackOn, bg, active);
        Draw.mix(trackBase, trackOff, trackOn, t);

        double lift = (pressed ? 0.12 : 0.0) + 0.06 * hp;
        Draw.solid(track, trackBase, lift);

        Draw.solid(borderOff, bg, 0.145 + 0.06 * hp);
        Draw.solid(borderOn, trackOn, 0.14 + 0.06 * hp);
        Draw.mix(border, borderOff, borderOn, t);

        Draw.solid(knobOff, text, -0.53);
        Draw.solid(knobOn, text, 0.92);
        Draw.mix(knob, knobOff, knobOn, t);

        double h = toggleHeight();
        double w = toggleWidth();

        Draw.toggle(renderer, x + (width - w) / 2.0, y + (height - h) / 2.0, w, h, t, track, border, knob);
    }
}
