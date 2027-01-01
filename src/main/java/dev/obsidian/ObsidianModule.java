package dev.obsidian;

import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.gui.themes.meteor.MeteorWidget;
import meteordevelopment.meteorclient.gui.widgets.containers.WContainer;
import meteordevelopment.meteorclient.gui.widgets.pressable.WPressable;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.render.color.Color;

import java.util.Locale;

import static meteordevelopment.meteorclient.MeteorClient.mc;
import static org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_LEFT;
import static org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_RIGHT;

/**
 * Ruhige, dunkle Modulzeile mit feiner 1px-Trennlinie, schmalem Cyan-Akzentbalken links bei Aktivierung
 * und klar getrenntem Kapsel-Schalter rechts (OFF = links, ON = rechts).
 */
public class ObsidianModule extends WPressable implements MeteorWidget {
    private final Module module;
    private final String title;

    private final Color rowFill = new Color();
    private final Color hoverFill = new Color();
    private final Color dividerColor = new Color();
    private final Color textColor = new Color();
    private final Color trackOff = new Color();
    private final Color trackOn = new Color();
    private final Color trackColor = new Color();
    private final Color borderOff = new Color();
    private final Color borderOn = new Color();
    private final Color borderColor = new Color();
    private final Color knobOff = new Color();
    private final Color knobOn = new Color();
    private final Color knobColor = new Color();

    private double activeProgress;
    private double hoverProgress;

    public ObsidianModule(Module module, String title) {
        this.module = module;
        this.title = title.toUpperCase(Locale.ROOT);
        this.tooltip = module.description;
        this.activeProgress = module.isActive() ? 1 : 0;
    }

    private double toggleHeight() {
        return Math.max(6, Math.round(theme.textHeight() * 0.80));
    }

    private double toggleWidth() {
        return Math.round(toggleHeight() * 1.95);
    }

    @Override
    protected void onCalculateSize() {
        width = theme.scale(10) + theme.textWidth(title) + theme.scale(16) + toggleWidth() + theme.scale(10);
        height = theme.textHeight() + theme.scale(8);
    }

    @Override
    protected void onPressed(int button) {
        if (button == GLFW_MOUSE_BUTTON_LEFT) module.toggle();
        else if (button == GLFW_MOUSE_BUTTON_RIGHT) mc.setScreen(theme.moduleScreen(module));
    }

    /** Prüft in O(1), ob direkt über dieser Zeile eine weitere Modulzeile liegt. */
    private boolean hasModuleAbove() {
        if (!(parent instanceof WContainer container)) return false;
        var cells = container.cells;
        if (cells.isEmpty() || cells.getFirst().widget() == this) return false;
        if (cells.size() > 1 && cells.get(1).widget() == this && !(cells.getFirst().widget() instanceof ObsidianModule)) {
            return false;
        }
        return true;
    }

    @Override
    protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
        activeProgress = Draw.approach(activeProgress, module.isActive(), delta * 7);
        hoverProgress = Draw.approach(hoverProgress, mouseOver, delta * 8);
        double t = Draw.ease(activeProgress);
        double hp = Draw.ease(hoverProgress);

        Color bg = theme().backgroundColor.get();
        Color accent = theme().accentColor.get();
        Color text = theme().textColor.get();

        // Ruhiger, dunkler Zeilenhintergrund (~#1A1A1D bis #1E1E22), kein vollflächiges Blau bei aktiven Modulen
        Color moduleSurface = theme().moduleBackground.get();
        rowFill.r = moduleSurface.r;
        rowFill.g = moduleSurface.g;
        rowFill.b = moduleSurface.b;
        rowFill.a = Math.min(bg.a, 140);
        renderer.quad(x, y, width, height, rowFill);

        // Subtiles Hover-/Pressed-Highlight
        if (hp > 0 || pressed) {
            Color hovered = theme().backgroundColor.get(pressed, true);
            double strength = pressed ? 1.0 : hp;
            hoverFill.r = hovered.r;
            hoverFill.g = hovered.g;
            hoverFill.b = hovered.b;
            hoverFill.a = (int) (hovered.a * 0.75 * strength);
            renderer.quad(x, y, width, height, hoverFill);
        }

        // Feine 1px-Trennlinie (~#28282C) zwischen benachbarten Modulzeilen
        if (hasModuleAbove()) {
            Draw.solid(dividerColor, bg, 0.065);
            double inset = theme.scale(2);
            double lineH = Math.max(1.0, Math.round(theme.scale(1)));
            renderer.quad(x + inset, y, Math.max(0, width - inset * 2), lineH, dividerColor);
        }

        // Schmaler Cyan-/Hellblau-Balken links (~2–3 px) für aktive Module
        if (t > 0) {
            double barW = Math.max(2.0, Math.round(theme.scale(2.5)));
            double maxBarH = Math.max(2.0, height - theme.scale(3));
            double barH = Math.max(barW, maxBarH * t);
            Draw.rounded(renderer, x, y + (height - barH) / 2.0, barW, barH, barW / 2.0, accent);
        }

        // Inaktiv: klarer heller Text (~#F0F0F2); Aktiv: Cyan/Hellblau (~#5AC8FA)
        renderer.text(title, x + theme.scale(9), y + (height - theme.textHeight()) / 2.0,
            Draw.mix(textColor, text, accent, t), false);

        // Kapsel-Schalter rechts: OFF = links (~#303036 Track, ~#6E7075 Knopf), ON = rechts (~#2C5170 Track, #FFFFFF Knopf)
        Draw.solid(trackOff, bg, 0.095 + 0.04 * hp);
        Draw.toggleTrackOn(trackOn, bg, accent);
        if (hp > 0) Draw.solid(trackOn, trackOn, 0.06 * hp);
        Draw.mix(trackColor, trackOff, trackOn, t);

        Draw.solid(borderOff, bg, 0.145 + 0.05 * hp);
        Draw.solid(borderOn, trackOn, 0.14);
        Draw.mix(borderColor, borderOff, borderOn, t);

        Draw.solid(knobOff, text, -0.53);
        Draw.solid(knobOn, text, 0.92);
        Draw.mix(knobColor, knobOff, knobOn, t);

        double th = toggleHeight();
        double tw = toggleWidth();
        Draw.toggle(renderer, x + width - tw - theme.scale(9), y + (height - th) / 2.0, tw, th, t,
            trackColor, borderColor, knobColor);
    }
}
