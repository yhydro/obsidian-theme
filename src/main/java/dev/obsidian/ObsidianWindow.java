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
    private static final Color HEADER = new Color(29, 29, 37, 245);

    public ObsidianWindow(WWidget icon, String title) {
        super(icon, title.toUpperCase(Locale.ROOT));
    }

    @Override
    protected WHeader header(WWidget icon) {
        return new Header(icon);
    }

    @Override
    protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
        if (expanded || animProgress > 0) {
            renderer.quad(x, y + header.height, width, height - header.height, theme().backgroundColor.get());
        }
    }

    private class Header extends WHeader {
        Header(WWidget icon) {
            super(icon);
        }

        @Override
        protected void onCalculateWidgetPositions() {
            super.onCalculateWidgetPositions();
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
            renderer.quad(this, HEADER);
        }
    }
}
