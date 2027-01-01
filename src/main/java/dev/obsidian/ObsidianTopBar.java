package dev.obsidian;

import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.gui.tabs.Tab;
import meteordevelopment.meteorclient.gui.tabs.TabScreen;
import meteordevelopment.meteorclient.gui.tabs.Tabs;
import meteordevelopment.meteorclient.gui.themes.meteor.MeteorWidget;
import meteordevelopment.meteorclient.gui.widgets.WTopBar;
import meteordevelopment.meteorclient.utils.render.color.Color;

import static meteordevelopment.meteorclient.MeteorClient.mc;

/**
 * Abgerundete Tab-Leiste mit 1px-Rahmen. Inaktive Tabs sind gedämpft, Hover zeigt ein rundes Highlight,
 * der aktive Tab bekommt eine Akzent-Hinterlegung und einen schmalen Indikator unten.
 * Breiten ergeben sich aus den Tab-Namen, die Tabs selbst kommen aus Tabs.get().
 */
public class ObsidianTopBar extends WTopBar implements MeteorWidget {
    private final Color fill = new Color();
    private final Color border = new Color();

    // Die Basisklasse verlangt diese beiden Methoden. Die Tabs zeichnen sich unten selbst.
    @Override
    protected Color getButtonColor(boolean pressed, boolean hovered) {
        return theme().backgroundColor.get(pressed, hovered);
    }

    @Override
    protected Color getNameColor() {
        return theme().textColor.get();
    }

    @Override
    public void init() {
        for (Tab tab : Tabs.get()) {
            add(new TabButton(tab));
        }
    }

    @Override
    protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
        Color bg = theme().backgroundColor.get();
        Draw.solid(fill, bg, 0.04);
        Draw.solid(border, bg, 0.20);

        double bw = Math.max(1, Math.round(theme.scale(1)));
        Draw.outlined(renderer, x, y, width, height, theme.scale(7), bw, border, fill);
    }

    private class TabButton extends WTopBarButton {
        private final Tab tab;
        private final Color text = new Color();
        private final Color muted = new Color();
        private final Color surface = new Color();
        private final Color highlight = new Color();
        private final Color indicator = new Color();
        private double hover;
        private double active = -1;

        TabButton(Tab tab) {
            super(tab);
            this.tab = tab;
        }

        @Override
        protected void onCalculateSize() {
            super.onCalculateSize();
            // Etwas mehr Luft links/rechts, damit das Highlight den Text nicht berührt
            width += theme.scale(4);
        }

        private boolean isActive() {
            return mc.currentScreen instanceof TabScreen screen && screen.tab == tab;
        }

        @Override
        protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
            boolean isActive = isActive() || pressed;
            if (active < 0) active = isActive ? 1 : 0;

            hover = Draw.approach(hover, mouseOver, delta * 8);
            active = Draw.approach(active, isActive, delta * 8);
            double h = Draw.ease(hover);
            double a = Draw.ease(active);

            Color bg = theme().backgroundColor.get();
            Color accent = theme().accentColor.get();

            double inset = Math.min(theme.scale(2), Math.min(width, height) / 4);
            double hx = x + inset;
            double hy = y + inset;
            double hw = Math.max(0, width - inset * 2);
            double hh = Math.max(0, height - inset * 2);
            double radius = theme.scale(5);

            // Hover: dezentes rundes Highlight, nur wenn der Tab nicht aktiv ist
            if (h > 0 && a < 1) {
                Draw.solid(surface, bg, 0.16);
                highlight.r = surface.r;
                highlight.g = surface.g;
                highlight.b = surface.b;
                highlight.a = (int) (255 * h * (1 - a));
                Draw.rounded(renderer, hx, hy, hw, hh, radius, highlight);
            }

            // Aktiv: Akzent-Hinterlegung
            if (a > 0) {
                highlight.r = accent.r;
                highlight.g = accent.g;
                highlight.b = accent.b;
                highlight.a = (int) (70 * a);
                Draw.rounded(renderer, hx, hy, hw, hh, radius, highlight);
            }

            // Text: inaktiv gedämpft, bei Hover und aktiv voll hell
            Color full = theme().textColor.get();
            Draw.mix(muted, full, Draw.solid(surface, bg, 0), 0.45);
            muted.a = full.a;
            Draw.mix(text, muted, a > 0 ? theme().titleTextColor.get() : full, Math.max(h, a));

            double textWidth = theme.textWidth(tab.name);
            renderer.text(tab.name, x + (width - textWidth) / 2, y + (height - theme.textHeight()) / 2, text, false);

            // Schmaler Indikator unten
            if (a > 0) {
                double lineHeight = Math.max(1, Math.round(theme.scale(2)));
                double lineWidth = Math.min(hw, textWidth * 0.5 * a);
                indicator.r = accent.r;
                indicator.g = accent.g;
                indicator.b = accent.b;
                indicator.a = (int) (accent.a * a);
                Draw.rounded(renderer, x + (width - lineWidth) / 2, y + height - inset - lineHeight - theme.scale(2.5),
                    lineWidth, lineHeight, lineHeight / 2, indicator);
            }
        }
    }
}
