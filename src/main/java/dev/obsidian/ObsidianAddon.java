package dev.obsidian;

import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.gui.GuiThemes;

public class ObsidianAddon extends MeteorAddon {
    @Override
    public void onInitialize() {
        GuiThemes.add(new ObsidianTheme());
    }

    @Override
    public String getPackage() {
        return "dev.obsidian";
    }
}
