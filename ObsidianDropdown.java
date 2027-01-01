package dev.obsidian;

import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.gui.themes.meteor.MeteorWidget;
import meteordevelopment.meteorclient.gui.widgets.input.WDropdown;
import meteordevelopment.meteorclient.utils.render.color.Color;

/** Abgerundetes Auswahlmenü. */
public class ObsidianDropdown<T> extends WDropdown<T> implements MeteorWidget {
    private static final Color IDLE = new Color(44, 44, 55);
    private static final Color HOVER = new Color(62, 62, 78);
    private static final Color LIST = new Color(30, 30, 39);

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
        double pad = pad();
        double size = theme.textHeight();

        Draw.rounded(renderer, x, y, width, height, theme.scale(5), mouseOver ? HOVER : IDLE);

        String text = get().toString();
        renderer.text(text, x + pad + maxValueWidth / 2 - theme.textWidth(text) / 2, y + pad, theme().textColor.get(), false);
        renderer.rotatedQuad(x + pad + maxValueWidth + pad, y + pad, size, size, 0, GuiRenderer.TRIANGLE, theme().textColor.get());
    }

    private static class Root extends WDropdownRoot implements MeteorWidget {
        @Override
        protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
            Draw.rounded(renderer, x, y, width, height, theme.scale(5), false, true, LIST);
        }
    }

    private class Value extends WDropdownValue implements MeteorWidget {
        @Override
        protected void onCalculateSize() {
            double pad = pad();

            width = pad + theme.textWidth(value.toString()) + pad;
            height = pad + theme.textHeight() + pad;
        }

        @Override
        protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
            if (mouseOver) Draw.rounded(renderer, x, y, width, height, theme.scale(4), HOVER);

            String text = value.toString();
            renderer.text(text, x + width / 2 - theme.textWidth(text) / 2, y + pad(), theme().textColor.get(), false);
        }
    }
}
