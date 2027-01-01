package dev.obsidian;

import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.gui.themes.meteor.MeteorWidget;
import meteordevelopment.meteorclient.gui.widgets.pressable.WPressable;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.render.color.Color;

import java.util.Locale;

import static org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_LEFT;
import static org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_RIGHT;
import static meteordevelopment.meteorclient.MeteorClient.mc;

/** Modulzeile: Name links, Schalter rechts, blauer Balken wenn aktiv. */
public class ObsidianModule extends WPressable implements MeteorWidget {
    private static final Color TRACK = new Color(52, 52, 62);
    private static final Color KNOB_OFF = new Color(130, 130, 140);

    private final Module module;
    private final String title;

    private final Color rowColor = new Color();
    private final Color textColor = new Color();
    private final Color knobColor = new Color();
    private double activeProgress;
    private double hoverProgress;

    public ObsidianModule(Module module, String title) {
        this.module = module;
        this.title = title.toUpperCase(Locale.ROOT);
        this.tooltip = module.description;
        this.activeProgress = module.isActive() ? 1 : 0;
    }

    @Override
    protected void onCalculateSize() {
        double toggle = theme.textHeight() * 1.3;

        width = theme.scale(8) + theme.textWidth(title) + theme.scale(16) + toggle + theme.scale(8);
        height = theme.textHeight() + theme.scale(9);
    }

    @Override
    protected void onPressed(int button) {
        if (button == GLFW_MOUSE_BUTTON_LEFT) module.toggle();
        else if (button == GLFW_MOUSE_BUTTON_RIGHT) mc.setScreen(theme.moduleScreen(module));
    }

    @Override
    protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
        activeProgress = Draw.approach(activeProgress, module.isActive(), delta * 7);
        hoverProgress = Draw.approach(hoverProgress, mouseOver, delta * 8);
        double t = Draw.ease(activeProgress);

        // Hintergrund blendet bei Hover und Aktivierung weich ein
        double strength = Math.max(t, hoverProgress);
        if (strength > 0) {
            Color base = hoverProgress > 0 ? theme().backgroundColor.get(pressed, true) : theme().moduleBackground.get();
            rowColor.r = base.r;
            rowColor.g = base.g;
            rowColor.b = base.b;
            rowColor.a = (int) (base.a * strength);
            renderer.quad(this, rowColor);
        }

        // Balken wächst aus der Mitte
        if (t > 0) renderer.quad(x, y + height * (1 - t) / 2, theme.scale(3), height * t, theme().accentColor.get());

        renderer.text(title, x + theme.scale(8), y + (height - theme.textHeight()) / 2,
            Draw.mix(textColor, theme().textColor.get(), theme().titleTextColor.get(), t), false);

        double h = theme.textHeight() * 0.7;
        double w = theme.textHeight() * 1.3;

        Draw.toggle(renderer, x + width - w - theme.scale(8), y + (height - h) / 2, w, h, t,
            TRACK, Draw.mix(knobColor, KNOB_OFF, theme().accentColor.get(), t));
    }
}
