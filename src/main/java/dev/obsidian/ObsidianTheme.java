package dev.obsidian;

import dev.obsidian.mixin.GuiThemeAccessor;
import meteordevelopment.meteorclient.gui.renderer.packer.GuiTexture;
import meteordevelopment.meteorclient.gui.themes.meteor.MeteorGuiTheme;
import meteordevelopment.meteorclient.gui.widgets.WWidget;
import meteordevelopment.meteorclient.gui.widgets.containers.WWindow;
import meteordevelopment.meteorclient.gui.widgets.input.WDropdown;
import meteordevelopment.meteorclient.gui.widgets.input.WSlider;
import meteordevelopment.meteorclient.gui.widgets.pressable.WButton;
import meteordevelopment.meteorclient.gui.widgets.pressable.WCheckbox;
import meteordevelopment.meteorclient.gui.widgets.pressable.WTriangle;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;

/** Erbt vom Meteor-Theme und ersetzt nur Fenster, Module und den Einklapp-Button. */
public class ObsidianTheme extends MeteorGuiTheme {
    public ObsidianTheme() {
        // Eigener Name, sonst würde das Standard-Theme überschrieben
        ((GuiThemeAccessor) (Object) this).obsidian$setName("Obsidian");

        // Startwerte. Gespeicherte Einstellungen überschreiben sie.
        categoryIcons.set(true);
        color("accent-color", 60, 130, 255, 255);
        color("checkbox-color", 60, 130, 255, 255);
        color("title-text-color", 170, 235, 255, 255);
        color("text-color", 235, 235, 240, 255);
        color("background-color", 22, 22, 28, 235);
        color("hovered-background-color", 45, 45, 55, 235);
        color("pressed-background-color", 55, 55, 68, 235);
        color("module-background-color", 34, 34, 44, 255);
        color("slider-left-color", 60, 130, 255, 255);
        color("slider-handle-color", 90, 160, 255, 255);
        color("hovered-slider-handle-color", 120, 180, 255, 255);
        color("pressed-slider-handle-color", 150, 200, 255, 255);
    }

    @SuppressWarnings("unchecked")
    private void color(String name, int r, int g, int b, int a) {
        ((Setting<SettingColor>) settings.get(name)).set(new SettingColor(r, g, b, a));
    }

    @Override
    public WWindow window(WWidget icon, String title) {
        return w(new ObsidianWindow(icon, title));
    }

    @Override
    public WWidget module(Module module, String title) {
        return w(new ObsidianModule(module, title));
    }

    @Override
    public WCheckbox checkbox(boolean checked) {
        return w(new ObsidianCheckbox(checked));
    }

    @Override
    public WSlider slider(double value, double min, double max) {
        return w(new ObsidianSlider(value, min, max));
    }

    @Override
    public <T> WDropdown<T> dropdown(T[] values, T value) {
        return w(new ObsidianDropdown<>(values, value));
    }

    @Override
    protected WButton button(String text, GuiTexture texture) {
        return w(new ObsidianButton(text, texture));
    }

    @Override
    public WTriangle triangle() {
        return w(new ObsidianCollapseButton());
    }
}
