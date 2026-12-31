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

    public ObsidianModule(Module module, String title) {
        this.module = module;
        this.title = title.toUpperCase(Locale.ROOT);
        this.tooltip = module.description;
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
        boolean active = module.isActive();

        if (mouseOver) renderer.quad(this, theme().backgroundColor.get(pressed, true));
        else if (active) renderer.quad(this, theme().moduleBackground.get());

        if (active) renderer.quad(x, y, theme.scale(3), height, theme().accentColor.get());

        renderer.text(title, x + theme.scale(8), y + (height - theme.textHeight()) / 2,
            active ? theme().titleTextColor.get() : theme().textColor.get(), false);

        // Schalter: abgerundete Leiste mit runder Kugel
        double h = theme.textHeight() * 0.7;
        double w = theme.textHeight() * 1.3;
        double tx = x + width - w - theme.scale(8);
        double ty = y + (height - h) / 2;

        renderer.quad(tx, ty, h, h, GuiRenderer.CIRCLE, TRACK);
        renderer.quad(tx + w - h, ty, h, h, GuiRenderer.CIRCLE, TRACK);
        renderer.quad(tx + h / 2, ty, w - h, h, TRACK);

        renderer.quad(active ? tx + w - h : tx, ty, h, h, GuiRenderer.CIRCLE,
            active ? theme().accentColor.get() : KNOB_OFF);
    }
}
