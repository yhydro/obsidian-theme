package dev.obsidian;

import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.gui.themes.meteor.MeteorWidget;
import meteordevelopment.meteorclient.gui.widgets.input.WDropdown;
import meteordevelopment.meteorclient.utils.render.color.Color;

/** Abgerundetes Auswahlmenü. Im geöffneten Zustand schließt der Kopf bündig an die Liste an. */
public class ObsidianDropdown<T> extends WDropdown<T> implements MeteorWidget {
    private static final double LIST_RADIUS = 5;

    private final Color idle = new Color();
    private final Color hovered = new Color();
    private final Color head = new Color();
    private final Color arrow = new Color();
    private double hover;

    public ObsidianDropdown(T[] values, T value) {
        super(values, value);
    }

    @Override
    protected WDropdownRoot createRootWidget() {
        return new Root();
    }

    @Override
    protected WDropdownValue createValueWidget() {
        return new Value();
    }

    @Override
    protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
        hover = Draw.approach(hover, mouseOver, delta * 8);

        double pad = pad();
        double size = theme.textHeight();
        boolean open = expanded || animProgress > 0;

        Color bg = theme().backgroundColor.get();
        Draw.solid(idle, bg, 0.10);
        Draw.solid(hovered, bg, 0.20);

        // Gedrückt: Akzentfarbe. Offen: Hover-Farbe bleibt stehen, Pfeil zeigt nach oben.
        Color fill;
        if (pressed) fill = theme().accentColor.get();
        else if (open) fill = hovered;
        else fill = Draw.mix(head, idle, hovered, Draw.ease(hover));

        // Unten eckig, solange die Liste offen ist
        Draw.rounded(renderer, x, y, width, height, theme.scale(5), true, !open, fill);

        String text = get().toString();
        renderer.text(text, x + pad + maxValueWidth / 2 - theme.textWidth(text) / 2, y + pad, theme().textColor.get(), false);

        Color arrowColor = open ? Draw.mix(arrow, theme().textColor.get(), theme().accentColor.get(), animProgress)
            : theme().textColor.get();
        renderer.rotatedQuad(x + pad + maxValueWidth + pad, y + pad, size, size, 180 * animProgress, GuiRenderer.TRIANGLE, arrowColor);
    }

    private class Root extends WDropdownRoot implements MeteorWidget {
        private final Color listColor = new Color();

        @Override
        protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
            Color list = Draw.solid(listColor, theme().backgroundColor.get(), 0.05);
            Draw.rounded(renderer, x, y, width, height, theme.scale(LIST_RADIUS), false, true, list);
        }
    }

    private class Value extends WDropdownValue implements MeteorWidget {
        private final Color rowColor = new Color();
        private final Color hoverColor = new Color();
        private double hover;

        @Override
        protected void onCalculateSize() {
            double pad = pad();

            width = pad + theme.textWidth(value.toString()) + pad;
            height = pad + theme.textHeight() + pad;
        }

        @Override
        protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
            hover = Draw.approach(hover, mouseOver, delta * 10);

            // Eckenradius passend zum Innenabstand der Liste, damit nichts über die Rundung ragt
            double inset = Math.max(0, x - root.x);
            double radius = Math.max(1, theme.scale(LIST_RADIUS) - inset);

            Color base = pressed ? theme().accentColor.get() : Draw.solid(hoverColor, theme().backgroundColor.get(), 0.20);
            double strength = pressed ? 1 : Draw.ease(hover);

            if (strength > 0) {
                rowColor.r = base.r;
                rowColor.g = base.g;
                rowColor.b = base.b;
                rowColor.a = (int) (base.a * strength);
                Draw.rounded(renderer, x, y, width, height, radius, rowColor);
            }

            // Aktuell gewählter Wert in Akzentfarbe
            boolean selected = value.equals(get());
            String text = value.toString();
            renderer.text(text, x + width / 2 - theme.textWidth(text) / 2, y + pad(),
                selected ? theme().accentColor.get() : theme().textColor.get(), false);
        }
    }
}
