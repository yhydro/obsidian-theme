package dev.obsidian;

import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.gui.GuiThemes;
import meteordevelopment.meteorclient.systems.hud.Hud;
import meteordevelopment.meteorclient.systems.hud.HudGroup;

public class ObsidianAddon extends MeteorAddon {
    public static final HudGroup HUD_GROUP = new HudGroup("Obsidian");

    @Override
    public void onInitialize() {
        GuiThemes.add(new ObsidianTheme());
        Hud.get().register(ObsidianArmorHud.INFO);
    }

    @Override
    public String getPackage() {
        return "dev.obsidian";
    }
}
