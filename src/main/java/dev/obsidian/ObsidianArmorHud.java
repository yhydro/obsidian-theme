package dev.obsidian;

import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.hud.HudElement;
import meteordevelopment.meteorclient.systems.hud.HudElementInfo;
import meteordevelopment.meteorclient.systems.hud.HudRenderer;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.util.ArrayList;
import java.util.List;

import static meteordevelopment.meteorclient.MeteorClient.mc;

/** Kompaktes Rüstungs-HUD im Obsidian-Stil mit Haltbarkeitsbalken und Textanzeige. */
public class ObsidianArmorHud extends HudElement {
    public static final HudElementInfo<ObsidianArmorHud> INFO = new HudElementInfo<>(
        ObsidianAddon.HUD_GROUP,
        "obsidian-armor",
        "Zeigt getragene Rüstung mit Haltbarkeitsbalken im Obsidian-Design.",
        ObsidianArmorHud::new
    );

    private static final EquipmentSlot[] ARMOR_SLOTS = {
        EquipmentSlot.HEAD,
        EquipmentSlot.CHEST,
        EquipmentSlot.LEGS,
        EquipmentSlot.FEET
    };

    private static final Color TRACK_COLOR = new Color(52, 52, 62, 255);

    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgColors = settings.createGroup("Farben");

    private final Setting<Orientation> orientation = sgGeneral.add(new EnumSetting.Builder<Orientation>()
        .name("ausrichtung")
        .description("Ordnet die Rüstungsteile untereinander oder nebeneinander an.")
        .defaultValue(Orientation.Vertical)
        .build()
    );

    private final Setting<DurabilityMode> durabilityMode = sgGeneral.add(new EnumSetting.Builder<DurabilityMode>()
        .name("haltbarkeit")
        .description("Format für die Haltbarkeitsanzeige.")
        .defaultValue(DurabilityMode.Percent)
        .build()
    );

    private final Setting<Boolean> showBar = sgGeneral.add(new BoolSetting.Builder()
        .name("balken")
        .description("Zeichnet einen farbigen Haltbarkeitsbalken.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> showVanillaOverlay = sgGeneral.add(new BoolSetting.Builder()
        .name("vanilla-overlay")
        .description("Lässt den kleinen Standard-Haltbarkeitsbalken im Item-Icon sichtbar.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Boolean> shadow = sgGeneral.add(new BoolSetting.Builder()
        .name("text-schatten")
        .description("Aktiviert Schatten hinter den Zahlen.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Double> scale = sgGeneral.add(new DoubleSetting.Builder()
        .name("skalierung")
        .description("Größe der gesamten Anzeige.")
        .defaultValue(1.0)
        .min(0.5)
        .sliderRange(0.5, 2.5)
        .build()
    );

    private final Setting<SettingColor> backgroundColor = sgColors.add(new ColorSetting.Builder()
        .name("hintergrund")
        .defaultValue(new SettingColor(22, 22, 28, 235))
        .build()
    );

    private final Setting<SettingColor> accentColor = sgColors.add(new ColorSetting.Builder()
        .name("akzent")
        .defaultValue(new SettingColor(60, 130, 255, 255))
        .build()
    );

    private final Setting<SettingColor> highColor = sgColors.add(new ColorSetting.Builder()
        .name("haltbarkeit-hoch")
        .defaultValue(new SettingColor(70, 210, 130, 255))
        .build()
    );

    private final Setting<SettingColor> midColor = sgColors.add(new ColorSetting.Builder()
        .name("haltbarkeit-mittel")
        .defaultValue(new SettingColor(245, 190, 65, 255))
        .build()
    );

    private final Setting<SettingColor> lowColor = sgColors.add(new ColorSetting.Builder()
        .name("haltbarkeit-niedrig")
        .defaultValue(new SettingColor(235, 75, 85, 255))
        .build()
    );

    private List<ItemStack> previewStacks;

    public ObsidianArmorHud() {
        super(INFO);
    }

    @Override
    public void render(HudRenderer renderer) {
        List<ItemStack> stacks = getStacks();
        if (stacks.isEmpty()) {
            setSize(0, 0);
            return;
        }

        double s = scale.get();
        double padding = 6 * s;
        double accentWidth = 2 * s;
        double leftPad = padding + accentWidth;
        double iconSize = 16 * s;
        double gap = 4 * s;
        double slotGap = 5 * s;
        double barHeight = 3 * s;

        boolean drawText = durabilityMode.get() != DurabilityMode.None;
        boolean drawBar = showBar.get();
        double textH = drawText ? renderer.textHeight(shadow.get(), s) : 0;

        boolean anyDamageable = false;
        double maxTextW = 0;

        for (ItemStack stack : stacks) {
            if (!stack.isDamageable()) continue;
            anyDamageable = true;
            if (drawText) {
                String label = formatDurability(stack);
                maxTextW = Math.max(maxTextW, renderer.textWidth(label, shadow.get(), s));
            }
        }

        boolean showInfo = anyDamageable && (drawText || drawBar);

        if (orientation.get() == Orientation.Vertical) {
            renderVertical(renderer, stacks, s, padding, accentWidth, leftPad, iconSize, gap, slotGap, barHeight, textH, maxTextW, drawText, drawBar, showInfo);
        } else {
            renderHorizontal(renderer, stacks, s, padding, accentWidth, leftPad, iconSize, slotGap, barHeight, textH, maxTextW, drawText, drawBar, showInfo);
        }
    }

    private void renderVertical(
        HudRenderer renderer,
        List<ItemStack> stacks,
        double s,
        double padding,
        double accentWidth,
        double leftPad,
        double iconSize,
        double gap,
        double slotGap,
        double barHeight,
        double textH,
        double maxTextW,
        boolean drawText,
        boolean drawBar,
        boolean showInfo
    ) {
        double infoWidth = showInfo ? Math.max(drawBar ? 38 * s : 0, maxTextW) : 0;
        double infoBlockH = 0;
        if (drawText) infoBlockH += textH;
        if (drawText && drawBar) infoBlockH += 2 * s;
        if (drawBar) infoBlockH += barHeight;

        double rowHeight = showInfo ? Math.max(iconSize, infoBlockH) : iconSize;
        double totalWidth = leftPad + iconSize + (showInfo ? gap + infoWidth : 0) + padding;
        double totalHeight = padding * 2 + stacks.size() * rowHeight + (stacks.size() - 1) * slotGap;

        setSize(totalWidth, totalHeight);

        renderer.quad(x, y, totalWidth, totalHeight, backgroundColor.get());
        renderer.quad(x, y, accentWidth, totalHeight, accentColor.get());

        double contentX = x + leftPad;
        double infoX = contentX + iconSize + gap;

        for (int i = 0; i < stacks.size(); i++) {
            ItemStack stack = stacks.get(i);
            double ry = y + padding + i * (rowHeight + slotGap);
            double iconY = ry + (rowHeight - iconSize) / 2.0;

            renderer.item(stack, (int) Math.round(contentX), (int) Math.round(iconY), (float) s, showVanillaOverlay.get());

            if (!showInfo || !stack.isDamageable()) continue;

            double ratio = getDurabilityRatio(stack);
            Color durColor = getDurabilityColor(ratio);
            double cy = ry + (rowHeight - infoBlockH) / 2.0;

            if (drawText) {
                renderer.text(formatDurability(stack), infoX, cy, durColor, shadow.get(), s);
                cy += textH + (drawBar ? 2 * s : 0);
            }

            if (drawBar) {
                renderer.quad(infoX, cy, infoWidth, barHeight, TRACK_COLOR);
                renderer.quad(infoX, cy, infoWidth * ratio, barHeight, durColor);
            }
        }
    }

    private void renderHorizontal(
        HudRenderer renderer,
        List<ItemStack> stacks,
        double s,
        double padding,
        double accentWidth,
        double leftPad,
        double iconSize,
        double slotGap,
        double barHeight,
        double textH,
        double maxTextW,
        boolean drawText,
        boolean drawBar,
        boolean showInfo
    ) {
        double slotWidth = Math.max(showInfo ? 28 * s : iconSize, maxTextW);
        double slotHeight = iconSize;
        if (showInfo && drawBar) slotHeight += 2 * s + barHeight;
        if (showInfo && drawText) slotHeight += 2 * s + textH;

        double totalWidth = leftPad + stacks.size() * slotWidth + (stacks.size() - 1) * slotGap + padding;
        double totalHeight = padding * 2 + slotHeight;

        setSize(totalWidth, totalHeight);

        renderer.quad(x, y, totalWidth, totalHeight, backgroundColor.get());
        renderer.quad(x, y, accentWidth, totalHeight, accentColor.get());

        double contentX = x + leftPad;

        for (int i = 0; i < stacks.size(); i++) {
            ItemStack stack = stacks.get(i);
            double sx = contentX + i * (slotWidth + slotGap);
            double iconX = sx + (slotWidth - iconSize) / 2.0;
            double cy = y + padding;

            renderer.item(stack, (int) Math.round(iconX), (int) Math.round(cy), (float) s, showVanillaOverlay.get());
            cy += iconSize;

            if (!showInfo || !stack.isDamageable()) continue;

            double ratio = getDurabilityRatio(stack);
            Color durColor = getDurabilityColor(ratio);

            if (drawBar) {
                cy += 2 * s;
                renderer.quad(sx, cy, slotWidth, barHeight, TRACK_COLOR);
                renderer.quad(sx, cy, slotWidth * ratio, barHeight, durColor);
                cy += barHeight;
            }

            if (drawText) {
                cy += 2 * s;
                String label = formatDurability(stack);
                double textW = renderer.textWidth(label, shadow.get(), s);
                renderer.text(label, sx + (slotWidth - textW) / 2.0, cy, durColor, shadow.get(), s);
            }
        }
    }

    private List<ItemStack> getStacks() {
        List<ItemStack> result = new ArrayList<>(4);

        if (mc.player != null) {
            for (EquipmentSlot slot : ARMOR_SLOTS) {
                ItemStack stack = mc.player.getEquippedStack(slot);
                if (!stack.isEmpty()) result.add(stack);
            }
        }

        if (result.isEmpty() && isInEditor()) {
            return getPreviewStacks();
        }

        return result;
    }

    private List<ItemStack> getPreviewStacks() {
        if (previewStacks == null) {
            previewStacks = List.of(
                createPreviewStack(Items.NETHERITE_HELMET, 0.94),
                createPreviewStack(Items.NETHERITE_CHESTPLATE, 0.68),
                createPreviewStack(Items.NETHERITE_LEGGINGS, 0.38),
                createPreviewStack(Items.NETHERITE_BOOTS, 0.16)
            );
        }
        return previewStacks;
    }

    private ItemStack createPreviewStack(Item item, double remainingRatio) {
        ItemStack stack = new ItemStack(item);
        int max = stack.getMaxDamage();
        stack.setDamage((int) Math.round(max * (1.0 - remainingRatio)));
        return stack;
    }

    private double getDurabilityRatio(ItemStack stack) {
        int max = stack.getMaxDamage();
        if (max <= 0) return 0.0;
        int remaining = Math.max(0, max - stack.getDamage());
        return Math.max(0.0, Math.min(1.0, (double) remaining / max));
    }

    private String formatDurability(ItemStack stack) {
        int max = stack.getMaxDamage();
        int remaining = Math.max(0, max - stack.getDamage());
        int percent = (int) Math.round(getDurabilityRatio(stack) * 100.0);

        return switch (durabilityMode.get()) {
            case Percent -> percent + "%";
            case Remaining -> String.valueOf(remaining);
            case Fraction -> remaining + "/" + max;
            case None -> "";
        };
    }

    private Color getDurabilityColor(double ratio) {
        if (ratio > 0.5) return highColor.get();
        if (ratio > 0.25) return midColor.get();
        return lowColor.get();
    }

    public enum Orientation {
        Vertical,
        Horizontal
    }

    public enum DurabilityMode {
        Percent,
        Remaining,
        Fraction,
        None
    }
}
