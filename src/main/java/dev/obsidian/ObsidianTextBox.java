package dev.obsidian;

import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.gui.themes.meteor.MeteorWidget;
import meteordevelopment.meteorclient.gui.themes.meteor.widgets.WMeteorLabel;
import meteordevelopment.meteorclient.gui.utils.CharFilter;
import meteordevelopment.meteorclient.gui.widgets.WWidget;
import meteordevelopment.meteorclient.gui.widgets.containers.WContainer;
import meteordevelopment.meteorclient.gui.widgets.containers.WVerticalList;
import meteordevelopment.meteorclient.gui.widgets.input.WTextBox;
import meteordevelopment.meteorclient.utils.render.color.Color;

/**
 * Abgerundetes Textfeld mit 1px-Rahmen. Hover hellt den Rahmen auf, Fokus färbt ihn in der Akzentfarbe.
 * Eingabe, Markierung, Clipboard, Scrollen, Filter und Maskierung bleiben komplett in WTextBox.
 * Zahlenfelder (WIntEdit/WDoubleEdit) und Suchfelder erzeugen ihr Feld über theme.textBox() und erben das Aussehen.
 */
public class ObsidianTextBox extends WTextBox implements MeteorWidget {
    private final Color fillIdle = new Color();
    private final Color fillHover = new Color();
    private final Color fill = new Color();
    private final Color borderIdle = new Color();
    private final Color borderHover = new Color();
    private final Color border = new Color();
    private final Color borderMix = new Color();
    private final Color listFill = new Color();
    private final Color listBorder = new Color();

    private boolean cursorVisible;
    private double cursorTimer;
    private double cursorAlpha;
    private double hover;
    private double focus;

    public ObsidianTextBox(String text, String placeholder, CharFilter filter, Class<? extends Renderer> renderer) {
        super(text, placeholder, filter, renderer);
    }

    /**
     * Etwas mehr seitlicher Abstand als Meteor. Die Basisklasse nutzt pad() auch für Klick-Position,
     * Textbreite und Überlauf, daher bleibt alles konsistent. Die Höhe wird unten wieder korrigiert.
     */
    @Override
    public double pad() {
        return super.pad() + theme.scale(2);
    }

    @Override
    protected void onCalculateSize() {
        super.onCalculateSize();
        height = super.pad() * 2 + theme.textHeight();
    }

    private double borderWidth() {
        return Math.max(1, Math.round(theme.scale(1)));
    }

    @Override
    protected WContainer createCompletionsRootWidget() {
        return new WVerticalList() {
            @Override
            protected void onRender(GuiRenderer r, double mouseX, double mouseY, double delta) {
                drawCompletions(r, this);
            }
        };
    }

    private void drawCompletions(GuiRenderer r, WWidget widget) {
        Color bg = theme().backgroundColor.get();
        Draw.solid(listFill, bg, 0.05);
        Draw.solid(listBorder, bg, 0.26);
        Draw.outlined(r, widget.x, widget.y, widget.width, widget.height, theme.scale(5), false, true,
            borderWidth(), listBorder, listFill);
    }

    @SuppressWarnings("unchecked")
    @Override
    protected <T extends WWidget & ICompletionItem> T createCompletionsValueWidth(String completion, boolean selected) {
        return (T) new CompletionItem(completion, selected);
    }

    private static class CompletionItem extends WMeteorLabel implements ICompletionItem {
        private final Color highlight = new Color();
        private boolean selected;

        CompletionItem(String text, boolean selected) {
            super(text, false);
            this.selected = selected;
        }

        @Override
        protected void onRender(GuiRenderer r, double mouseX, double mouseY, double delta) {
            super.onRender(r, mouseX, mouseY, delta);

            if (selected) {
                Color accent = theme().accentColor.get();
                highlight.r = accent.r;
                highlight.g = accent.g;
                highlight.b = accent.b;
                highlight.a = 60;
                Draw.rounded(r, x, y, width, height, theme.scale(3), highlight);
            }
        }

        @Override
        public boolean isSelected() {
            return selected;
        }

        @Override
        public void setSelected(boolean selected) {
            this.selected = selected;
        }

        @Override
        public String getCompletion() {
            return text;
        }
    }

    @Override
    protected void onCursorChanged() {
        cursorVisible = true;
        cursorTimer = 0;
    }

    @Override
    protected void onRender(GuiRenderer r, double mouseX, double mouseY, double delta) {
        // Cursor-Blinken wie in Meteor
        if (cursorTimer >= 1) {
            cursorVisible = !cursorVisible;
            cursorTimer = 0;
        } else {
            cursorTimer += delta * 1.75;
        }

        hover = Draw.approach(hover, mouseOver, delta * 8);
        focus = Draw.approach(focus, focused, delta * 10);
        double h = Draw.ease(hover);
        double f = Draw.ease(focus);

        // Feld etwas dunkler als das Fenster, Rahmen heller; Fokus wechselt auf Akzentfarbe
        Color bg = theme().backgroundColor.get();
        Draw.solid(fillIdle, bg, -0.25);
        Draw.solid(fillHover, bg, -0.15);
        Draw.solid(borderIdle, bg, 0.14);
        Draw.solid(borderHover, bg, 0.26);

        Draw.mix(fill, fillIdle, fillHover, h);
        Draw.mix(borderMix, borderIdle, borderHover, h);
        Draw.mix(border, borderMix, theme().accentColor.get(), f);
        fill.a = 255;
        border.a = 255;

        double bw = borderWidth();
        Draw.outlined(r, x, y, width, height, theme.scale(5), bw, border, fill);

        double pad = pad();
        double textHeight = theme.textHeight();
        double textY = y + (height - textHeight) / 2;
        double overflow = getOverflowWidthForRender();

        double areaW = Math.max(0, width - pad * 2);
        double areaH = Math.max(0, height - bw * 2);
        r.scissorStart(x + pad, y + bw, areaW, areaH);

        if (!text.isEmpty()) {
            this.renderer.render(r, x + pad - overflow, textY, text, theme().textColor.get());
        } else if (placeholder != null) {
            this.renderer.render(r, x + pad - overflow, textY, placeholder, theme().placeholderColor.get());
        }

        // Markierung
        if (focused && (cursor != selectionStart || cursor != selectionEnd)) {
            double selStart = x + pad + getTextWidth(selectionStart) - overflow;
            double selEnd = x + pad + getTextWidth(selectionEnd) - overflow;
            r.quad(selStart, textY, selEnd - selStart, textHeight, theme().textHighlightColor.get());
        }

        // Cursor
        cursorAlpha = Math.clamp(cursorAlpha + delta * 10 * (focused && cursorVisible ? 1 : -1), 0, 1);
        if ((focused && cursorVisible) || cursorAlpha > 0) {
            r.setAlpha(cursorAlpha);
            r.quad(x + pad + getTextWidth(cursor) - overflow, textY, Math.max(1, theme.scale(1)), textHeight,
                theme().textColor.get());
            r.setAlpha(1);
        }

        r.scissorEnd();
    }
}
