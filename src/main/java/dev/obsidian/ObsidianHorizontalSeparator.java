package dev.obsidian;

import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.gui.themes.meteor.MeteorWidget;
import meteordevelopment.meteorclient.gui.widgets.WHorizontalSeparator;
import meteordevelopment.meteorclient.utils.render.color.Color;

/**
 * Dünne Trennlinie. Mit Text (auch Abschnitts-Überschriften wie "General", die Meteor über
 * section() und horizontalSeparator(title) baut): gedämpfte Überschrift links, Linie läuft rechts weiter.
 */
public class ObsidianHorizontalSeparator extends WHorizontalSeparator implements MeteorWidget {
    private final Color line = new Color();
    private final Color label = new Color();
    private final Color background = new Color();

    public ObsidianHorizontalSeparator(String text) {
        super(text);
    }

    @Override
    protected void onCalculateSize() {
        super.onCalculateSize();
        if (text != null) height += theme.scale(2);
    }

    @Override
    protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
        Color bg = theme().backgroundColor.get();
        Draw.solid(line, bg, 0.22);

        double thickness = Math.max(1, Math.round(theme.scale(1)));
        double lineY = y + Math.round((height - thickness) / 2.0);

        if (text == null) {
            renderer.quad(x, lineY, width, thickness, line);
            return;
        }

        // Gedämpfte Schriftfarbe: Textfarbe zum Hintergrund hin abgeschwächt
        Color text = theme().textColor.get();
        Draw.mix(label, text, Draw.solid(background, bg, 0), 0.4);
        label.a = text.a;

        double textX = x + theme.scale(2);
        double textY = y + (height - theme.textHeight()) / 2;
        renderer.text(this.text, textX, textY, label, false);

        double lineX = textX + textWidth + theme.scale(6);
        double lineWidth = x + width - lineX;
        if (lineWidth > 0) renderer.quad(lineX, lineY, lineWidth, thickness, line);
    }
}
