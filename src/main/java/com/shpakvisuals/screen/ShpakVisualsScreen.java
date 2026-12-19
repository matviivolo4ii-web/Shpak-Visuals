package com.shpakvisuals.screen;

import com.shpakvisuals.ShpakVisualsClient;
import com.shpakvisuals.config.ShpakVisualsConfig;
import com.shpakvisuals.config.VisualPreset;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Minimal native Minecraft settings screen; all controls modify live world effects. */
public final class ShpakVisualsScreen extends Screen {
    private static final int PANEL_WIDTH = 360;
    private static final int PANEL_HEIGHT = 330;
    private static final int ROW_HEIGHT = 25;
    private int panelLeft;
    private int panelTop;

    public ShpakVisualsScreen() {
        super(Text.literal("Shpak Visuals"));
    }

    @Override
    protected void init() {
        panelLeft = (this.width - PANEL_WIDTH) / 2;
        panelTop = (this.height - PANEL_HEIGHT) / 2;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.fill(panelLeft, panelTop, panelLeft + PANEL_WIDTH, panelTop + PANEL_HEIGHT, 0xEE101522);
        context.fill(panelLeft, panelTop, panelLeft + PANEL_WIDTH, panelTop + 2, 0xFF63C8F2);
        context.drawTextWithShadow(textRenderer, Text.literal("SHPAK VISUALS"), panelLeft + 18, panelTop + 15, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, Text.literal("IN-GAME WORLD RENDERING  •  FABRIC 1.21.4"),
                panelLeft + 18, panelTop + 31, 0xFF91A8C1);

        ShpakVisualsConfig config = ShpakVisualsClient.CONFIG;
        ShpakVisualsConfig.PresetSettings settings = config.currentSettings();
        int rowX = panelLeft + 14;
        int rowWidth = PANEL_WIDTH - 28;

        drawRow(context, rowX, panelTop + 55, rowWidth, "Visual preset", config.selectedPreset().displayName(), 0xFF8ED8FF, mouseX, mouseY);
        drawRow(context, rowX, panelTop + 87, rowWidth, "Visual effects", onOff(config.enabled), 0xFFFFFFFF, mouseX, mouseY);
        drawRow(context, rowX, panelTop + 119, rowWidth, "Atmospheric fog", onOff(config.fogEnabled), 0xFFFFFFFF, mouseX, mouseY);
        drawRow(context, rowX, panelTop + 151, rowWidth, "Ambient particles", onOff(config.ambientParticles), 0xFFFFFFFF, mouseX, mouseY);
        drawRow(context, rowX, panelTop + 183, rowWidth, "Colour tint", percent(settings.tintStrength, 2.0f), 0xFF9FE4F5, mouseX, mouseY);
        drawRow(context, rowX, panelTop + 215, rowWidth, "Fog density", percent(settings.fogDensity, 1.0f), 0xFFB9D5FF, mouseX, mouseY);
        drawRow(context, rowX, panelTop + 247, rowWidth, "Saturation", percent(settings.saturation, 2.0f), 0xFFFFD69B, mouseX, mouseY);
        drawRow(context, rowX, panelTop + 279, rowWidth, "Quality", config.quality, 0xFFC6B7FF, mouseX, mouseY);

        context.drawTextWithShadow(textRenderer,
                Text.literal("Preset/quality: click to cycle     Sliders: left −  /  right +"),
                panelLeft + 18, panelTop + 313, 0xFF8798AE);
        super.render(context, mouseX, mouseY, delta);
    }

    private void drawRow(DrawContext context, int x, int y, int width, String label,
                         String value, int valueColor, int mouseX, int mouseY) {
        boolean hovered = mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + ROW_HEIGHT;
        context.fill(x, y, x + width, y + ROW_HEIGHT, hovered ? 0xFF27364B : 0xFF1B2637);
        context.drawTextWithShadow(textRenderer, Text.literal(label), x + 10, y + 8, 0xFFE6ECF5);
        int valueWidth = textRenderer.getWidth(value);
        context.drawTextWithShadow(textRenderer, Text.literal(value), x + width - valueWidth - 12, y + 8, valueColor);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);

        int x = panelLeft + 14;
        int width = PANEL_WIDTH - 28;
        ShpakVisualsConfig config = ShpakVisualsClient.CONFIG;
        ShpakVisualsConfig.PresetSettings settings = config.currentSettings();

        if (hit(mouseX, mouseY, x, panelTop + 55, width)) {
            config.preset = config.selectedPreset().next().name();
            config.save();
            return true;
        }
        if (hit(mouseX, mouseY, x, panelTop + 87, width)) {
            config.enabled = !config.enabled;
            config.save();
            return true;
        }
        if (hit(mouseX, mouseY, x, panelTop + 119, width)) {
            config.fogEnabled = !config.fogEnabled;
            config.save();
            return true;
        }
        if (hit(mouseX, mouseY, x, panelTop + 151, width)) {
            config.ambientParticles = !config.ambientParticles;
            config.save();
            return true;
        }
        if (hit(mouseX, mouseY, x, panelTop + 183, width)) {
            settings.tintStrength = adjust(settings.tintStrength, mouseX, x, width, 0.10f, 0.0f, 2.0f);
            config.save();
            return true;
        }
        if (hit(mouseX, mouseY, x, panelTop + 215, width)) {
            settings.fogDensity = adjust(settings.fogDensity, mouseX, x, width, 0.08f, 0.0f, 1.0f);
            config.save();
            return true;
        }
        if (hit(mouseX, mouseY, x, panelTop + 247, width)) {
            settings.saturation = adjust(settings.saturation, mouseX, x, width, 0.10f, 0.0f, 2.0f);
            config.save();
            return true;
        }
        if (hit(mouseX, mouseY, x, panelTop + 279, width)) {
            config.cycleQuality();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private static boolean hit(double mouseX, double mouseY, int x, int y, int width) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + ROW_HEIGHT;
    }

    private static float adjust(float value, double mouseX, int x, int width,
                                float step, float min, float max) {
        float next = mouseX < x + width / 2.0 ? value - step : value + step;
        return ShpakVisualsConfig.clamp(next, min, max);
    }

    private static String onOff(boolean enabled) {
        return enabled ? "ON" : "OFF";
    }

    private static String percent(float value, float max) {
        return Math.round(ShpakVisualsConfig.clamp(value, 0.0f, max) * 100.0f) + "%";
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void close() {
        ShpakVisualsClient.CONFIG.save();
        super.close();
    }
}
