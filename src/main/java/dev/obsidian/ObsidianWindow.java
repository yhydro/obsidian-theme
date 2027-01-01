package dev.obsidian;

import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.gui.themes.meteor.MeteorWidget;
import meteordevelopment.meteorclient.gui.utils.Cell;
import meteordevelopment.meteorclient.gui.widgets.WLabel;
import meteordevelopment.meteorclient.gui.widgets.WWidget;
import meteordevelopment.meteorclient.gui.widgets.containers.WContainer;
import meteordevelopment.meteorclient.gui.widgets.containers.WWindow;
import meteordevelopment.meteorclient.utils.render.color.Color;

import java.util.Locale;

/** Dunkles Panel mit linksbündigem Titel. */
public class ObsidianWindow extends WWindow implements MeteorWidget {
    private final Color headerColor = new Color();

    public ObsidianWindow(WWidget icon, String title) {
        super(icon, title.toUpperCase(Locale.ROOT));
    }

    @Override
    protected WHeader header(WWidget icon) {
        return new Header(icon);
    }

    private double radius() {
        return theme.scale(7);
    }

    // Zusätzlicher Abstand rechts neben jedem Fenster
    private double gap() {
        return theme.scale(10);
    }

    @Override
    protected void onCalculateSize() {
        super.onCalculateSize();
        width += gap();
        widthRemove = gap(); // Kopfzeile und Liste bleiben schmaler
        height += radius(); // Platz für die runde Unterkante
    }

    @Override
    protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
        if (expanded || animProgress > 0) {
            Draw.rounded(renderer, x, y + header.height, width - gap(), height - header.height, radius(),
                false, true, theme().backgroundColor.get());
        }
    }

    private class Header extends WHeader {
        Header(WWidget icon) {
            super(icon);
        }

        @Override
        public void calculateWidgetPositions() {
            // Erst danach ausrichten: die inneren Listen positionieren sich zuletzt
            super.calculateWidgetPositions();
            alignTitle(this);
        }

        // Titel direkt hinter das Icon (bzw. an den linken Rand) schieben
        private void alignTitle(WContainer container) {
            double next = container.x + theme.scale(6);

            for (Cell<?> cell : container.cells) {
                WWidget widget = cell.widget();

                if (widget instanceof WLabel) {
                    widget.move(next - widget.x, 0);
                } else if (widget instanceof WContainer child) {
                    alignTitle(child);
                } else {
                    next = widget.x + widget.width + theme.scale(4);
                }
            }
        }

        @Override
        protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
            // Eingeklappt ist die Kopfzeile auch unten rund
            // Kopfzeile: etwas heller als der Fensterhintergrund, leicht deckender
            Color bg = theme().backgroundColor.get();
            Draw.shade(headerColor, bg, 0.05);
            headerColor.a = Math.min(255, bg.a + 10);

            Draw.rounded(renderer, x, y, width, height, radius(), true, !expanded && animProgress == 0, headerColor);
        }
    }
}
