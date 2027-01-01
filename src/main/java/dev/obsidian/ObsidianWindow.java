package dev.obsidian;

import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.gui.themes.meteor.MeteorWidget;
import meteordevelopment.meteorclient.gui.widgets.WLabel;
import meteordevelopment.meteorclient.gui.widgets.WWidget;
import meteordevelopment.meteorclient.gui.widgets.containers.WWindow;
import meteordevelopment.meteorclient.utils.render.color.Color;

import java.util.Locale;

/** Dunkles Panel ohne Kategorie-Icons mit zentriertem, fettem Mint-Cyan-Titel. */
public class ObsidianWindow extends WWindow implements MeteorWidget {
    private final Color headerColor = new Color();
    private final Color headerLine = new Color();
    private final Color boldPassColor = new Color();

    public ObsidianWindow(WWidget icon, String title) {
        // Keine Kategorie-Icons im Header; Titel einheitlich in Großbuchstaben
        super(null, title.toUpperCase(Locale.ROOT));
    }

    @Override
    public void init() {
        // Verhindert, dass ModulesScreen vor super.init() Minecraft-Item-Icons in den Header einhängt
        beforeHeaderInit = null;
        super.init();
    }

    @Override
    protected WHeader header(WWidget icon) {
        return new Header();
    }

    private double radius() {
        return theme.scale(5);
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

        // Unten ~4 px Innenabstand garantieren, damit die letzte Modulzeile nicht an die runde Außenkante stößt
        double minBottomPad = Math.max(0, 4.0 - Math.min(4.0, padding));
        height += theme.scale(minBottomPad);
    }

    @Override
    protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
        if (expanded || animProgress > 0) {
            Draw.rounded(renderer, x, y + header.height, width - gap(), height - header.height, radius(),
                false, true, theme().backgroundColor.get());
        }
    }

    private class Header extends WHeader {
        Header() {
            super(null);
        }

        @Override
        protected void renderWidget(WWidget widget, GuiRenderer renderer, double mouseX, double mouseY, double delta) {
            if (widget instanceof WLabel label) {
                String text = label.get();
                if (!text.isEmpty()) {
                    // Einheitlich zentrierter, fetter Titel in Mint-Cyan (titleTextColor) für alle Fenster inkl. SEARCH
                    Color titleCol = theme().titleTextColor.get();
                    double boldOffset = Math.max(0.5, theme.scale(0.6));
                    double lx = x + (width - label.width - boldOffset) / 2.0;
                    double ly = y + (height - label.height) / 2.0;

                    renderer.text(text, lx, ly, titleCol, true);

                    boldPassColor.set(titleCol);
                    if (titleCol.a < 245) boldPassColor.a = titleCol.a / 2;
                    renderer.text(text, lx + boldOffset, ly, boldPassColor, true);
                }
                return;
            }

            super.renderWidget(widget, renderer, mouseX, mouseY, delta);
        }

        @Override
        protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
            Color bg = theme().backgroundColor.get();

            // Kopfzeile etwas tiefer/dunkler als der Zeilenbereich, wie in der Vorlage
            Draw.shade(headerColor, bg, -0.28);
            headerColor.a = Math.min(255, bg.a + 7);

            boolean closed = !expanded && animProgress == 0;
            Draw.rounded(renderer, x, y, width, height, radius(), true, closed, headerColor);

            if (!closed) {
                Draw.solid(headerLine, bg, 0.05);
                double lineH = Math.max(1.0, Math.round(theme.scale(1)));
                renderer.quad(x, y + height - lineH, width, lineH, headerLine);
            }
        }
    }
}
