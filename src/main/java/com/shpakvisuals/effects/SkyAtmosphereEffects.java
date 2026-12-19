package com.shpakvisuals.effects;

import com.shpakvisuals.ShpakVisualsClient;
import com.shpakvisuals.config.ShpakVisualsConfig;
import com.shpakvisuals.config.VisualPreset;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Fog;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.world.World;
import org.joml.Vector4f;

/** The active fog colour grading and fog-distance module. */
public final class SkyAtmosphereEffects {
    private SkyAtmosphereEffects() {
    }

    public static Vector4f gradeFogColor(Vector4f vanilla, ClientWorld world) {
        ShpakVisualsConfig config = ShpakVisualsClient.CONFIG;
        if (config == null || !config.enabled || vanilla == null) return vanilla;

        VisualPreset preset = config.selectedPreset();
        ShpakVisualsConfig.PresetSettings settings = config.currentSettings();
        float dimensionScale = world.getRegistryKey().equals(World.NETHER) ? 0.62f
                : world.getRegistryKey().equals(World.END) ? 0.82f : 1.0f;

        float r = vanilla.x;
        float g = vanilla.y;
        float b = vanilla.z;

        // Preserve vanilla biome/weather colour as the base and apply a restrained preset tint.
        float tint = ShpakVisualsConfig.clamp(settings.tintStrength * preset.tintScale * 0.085f * dimensionScale, 0.0f, 0.20f);
        r = lerp(r, preset.red, tint);
        g = lerp(g, preset.green, tint);
        b = lerp(b, preset.blue, tint);

        // A gentle warm lift during sunrise and sunset in the Overworld.
        if (world.getRegistryKey().equals(World.OVERWORLD)) {
            float day = (world.getTimeOfDay() % 24000L) / 24000.0f;
            float dawn = 1.0f - Math.min(1.0f, cyclicDistance(day, 0.0f) / 0.085f);
            float sunset = 1.0f - Math.min(1.0f, Math.abs(day - 0.5f) / 0.085f);
            float warm = Math.max(dawn, sunset) * 0.075f * settings.tintStrength;
            r = lerp(r, 0.98f, warm);
            g = lerp(g, 0.63f, warm);
            b = lerp(b, 0.42f, warm);
        }

        float luminance = r * 0.2126f + g * 0.7152f + b * 0.0722f;
        float saturation = settings.saturation;
        r = clamp01(luminance + (r - luminance) * saturation);
        g = clamp01(luminance + (g - luminance) * saturation);
        b = clamp01(luminance + (b - luminance) * saturation);
        return new Vector4f(r, g, b, vanilla.w);
    }

    public static Fog adjustTerrainFog(Fog vanilla, BackgroundRenderer.FogType fogType) {
        ShpakVisualsConfig config = ShpakVisualsClient.CONFIG;
        if (config == null || !config.enabled || !config.fogEnabled || vanilla == null) return vanilla;
        if (fogType != BackgroundRenderer.FogType.FOG_TERRAIN) return vanilla;

        float density = config.currentSettings().fogDensity;
        // 0 = vanilla distance, 1 = a closer but still playable atmospheric horizon.
        float rangeScale = 1.0f - density * 0.34f;
        float start = Math.max(0.0f, vanilla.start() * rangeScale);
        float end = Math.max(start + 8.0f, vanilla.end() * rangeScale);
        return new Fog(start, end, vanilla.shape(), vanilla.red(), vanilla.green(),
                vanilla.blue(), vanilla.alpha());
    }

    private static float lerp(float from, float to, float amount) {
        return from + (to - from) * ShpakVisualsConfig.clamp(amount, 0.0f, 1.0f);
    }

    private static float cyclicDistance(float value, float target) {
        float distance = Math.abs(value - target);
        return Math.min(distance, 1.0f - distance);
    }

    private static float clamp01(float value) {
        return Math.max(0.0f, Math.min(1.0f, value));
    }
}
