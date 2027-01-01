package dev.obsidian;

import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.gui.widgets.WWidget;
import meteordevelopment.meteorclient.gui.widgets.containers.WSection;
import meteordevelopment.meteorclient.gui.widgets.pressable.WTriangle;

/**
 * Einklappbarer Abschnitt. Die Überschrift läuft über theme.horizontalSeparator(title) und damit über
 * unseren Separator, der Pfeil ist unser Collapse-Button (statt Meteors eigenem Dreieck).
 */
public class ObsidianSection extends WSection {
    public ObsidianSection(String title, boolean expanded, WWidget headerWidget) {
        super(title, expanded, headerWidget);
    }

    @Override
    protected WHeader createHeader() {
        return new Header(title);
    }

    private class Header extends WHeader {
        private WTriangle triangle;

        Header(String title) {
            super(title);
        }

        @Override
        public void init() {
            add(theme.horizontalSeparator(title)).expandX().centerY();

            if (headerWidget != null) add(headerWidget).centerY();

            triangle = theme.triangle();
            triangle.action = this::onClick;
            add(triangle).centerY();
        }

        @Override
        protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
            triangle.rotation = (1 - animProgress) * -90;
        }
    }
}
