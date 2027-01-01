package dev.obsidian;

import dev.obsidian.mixin.GuiThemeAccessor;
import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.renderer.packer.GuiTexture;
import meteordevelopment.meteorclient.gui.themes.meteor.MeteorGuiTheme;
import meteordevelopment.meteorclient.gui.utils.CharFilter;
import meteordevelopment.meteorclient.gui.widgets.WHorizontalSeparator;
import meteordevelopment.meteorclient.gui.widgets.WTopBar;
import meteordevelopment.meteorclient.gui.widgets.WVerticalSeparator;
import meteordevelopment.meteorclient.gui.widgets.WWidget;
import meteordevelopment.meteorclient.gui.widgets.containers.WSection;
import meteordevelopment.meteorclient.gui.widgets.containers.WView;
import meteordevelopment.meteorclient.gui.widgets.containers.WWindow;
import meteordevelopment.meteorclient.gui.widgets.input.WDropdown;
import meteordevelopment.meteorclient.gui.widgets.input.WSlider;
import meteordevelopment.meteorclient.gui.widgets.input.WTextBox;
import meteordevelopment.meteorclient.gui.widgets.pressable.WButton;
import meteordevelopment.meteorclient.gui.widgets.pressable.WCheckbox;
import meteordevelopment.meteorclient.gui.widgets.pressable.WTriangle;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import net.minecraft.nbt.NbtCompound;

/**
 * Erbt vom Meteor-Theme und ersetzt Fenster, Module, Buttons, Checkboxen, Slider, Dropdowns, Textfelder,
 * Separatoren (inkl. Abschnitts-Überschriften), Scroll-Ansicht und Top-Bar. Labels, Tooltips, Plus/Minus,
 * Favoriten-Stern und Account-Widgets bleiben bewusst Meteor-Standard.
 */
public class ObsidianTheme extends MeteorGuiTheme {
    private static final int PALETTE_VERSION = 2;

    public ObsidianTheme() {
        // Eigener Name, sonst würde das Standard-Theme überschrieben
        ((GuiThemeAccessor) (Object) this).obsidian$setName("Obsidian");

        applyDefaultPalette();
    }

    private void applyDefaultPalette() {
        categoryIcons.set(false);

        // Mint-Cyan für Kategorie-Header, Cyan/Hellblau für aktive Module, dunkles Anthrazit für Zeilen
        color("title-text-color", 86, 200, 184, 255);
        color("accent-color", 90, 200, 250, 255);
        color("checkbox-color", 90, 200, 250, 255);
        color("text-color", 240, 240, 242, 255);
        color("text-secondary-text-color", 145, 148, 156, 255);
        color("background-color", 26, 26, 29, 248);
        color("hovered-background-color", 35, 35, 40, 252);
        color("pressed-background-color", 43, 43, 50, 255);
        color("module-background-color", 28, 28, 32, 255);
        color("slider-left-color", 90, 200, 250, 255);
        color("slider-right-color", 48, 48, 54, 255);
        color("slider-handle-color", 240, 240, 242, 255);
        color("hovered-slider-handle-color", 255, 255, 255, 255);
        color("pressed-slider-handle-color", 90, 200, 250, 255);
    }

    @SuppressWarnings("unchecked")
    private void color(String name, int r, int g, int b, int a) {
        Setting<SettingColor> setting = (Setting<SettingColor>) settings.get(name);
        if (setting != null) {
            SettingColor c = new SettingColor(r, g, b, a);
            setting.getDefaultValue().set(c);
            setting.set(c);
        }
    }

    @Override
    public boolean categoryIcons() {
        return false;
    }

    @Override
    public NbtCompound toTag() {
        NbtCompound tag = super.toTag();
        tag.putInt("obsidianPalette", PALETTE_VERSION);
        return tag;
    }

    @Override
    public GuiTheme fromTag(NbtCompound tag) {
        super.fromTag(tag);
        // Einmalige Migration älterer Obsidian.nbt-Dateien auf die neue Vorlagen-Farbpalette (Fensterpositionen bleiben erhalten)
        if (tag.getInt("obsidianPalette", 0) < PALETTE_VERSION) {
            applyDefaultPalette();
        }
        return this;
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

    // Zahlen- und Suchfelder (WIntEdit, WDoubleEdit, ...) erzeugen ihr Feld ebenfalls hierüber
    @Override
    public WTextBox textBox(String text, String placeholder, CharFilter filter, Class<? extends WTextBox.Renderer> renderer) {
        return w(new ObsidianTextBox(text, placeholder, filter, renderer));
    }

    // Läuft auch für Abschnitts-Überschriften, weil ObsidianSection darauf aufbaut
    @Override
    public WHorizontalSeparator horizontalSeparator(String text) {
        return w(new ObsidianHorizontalSeparator(text));
    }

    @Override
    public WVerticalSeparator verticalSeparator() {
        return w(new ObsidianVerticalSeparator());
    }

    @Override
    public WSection section(String title, boolean expanded, WWidget headerWidget) {
        return w(new ObsidianSection(title, expanded, headerWidget));
    }

    @Override
    public WView view() {
        return w(new ObsidianView());
    }

    @Override
    public WTopBar topBar() {
        return w(new ObsidianTopBar());
    }
}
