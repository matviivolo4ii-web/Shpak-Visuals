package com.shpakvisuals.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/** Persistent client-only settings. Each visual preset keeps its own tuning values. */
public final class ShpakVisualsConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir().resolve("shpak-visuals.json");

    public int configVersion = 2;
    public boolean enabled = true;
    public boolean fogEnabled = true;
    public boolean ambientParticles = true;
    public String preset = VisualPreset.PULSE.name();
    public String quality = "BALANCED";
    public Map<String, PresetSettings> presetSettings = new HashMap<>();

    public ShpakVisualsConfig() {
        for (VisualPreset visualPreset : VisualPreset.values()) {
            presetSettings.put(visualPreset.name(), PresetSettings.defaults(visualPreset));
        }
    }

    public VisualPreset selectedPreset() {
        return VisualPreset.fromId(preset);
    }

    public PresetSettings currentSettings() {
        VisualPreset selected = selectedPreset();
        if (presetSettings == null) presetSettings = new HashMap<>();
        PresetSettings current = presetSettings.get(selected.name());
        if (current == null) {
            current = PresetSettings.defaults(selected);
            presetSettings.put(selected.name(), current);
        }
        return current;
    }

    public float qualityParticleScale() {
        return switch (quality == null ? "BALANCED" : quality) {
            case "LOW" -> 0.35f;
            case "HIGH" -> 1.0f;
            default -> 0.65f;
        };
    }

    public void cycleQuality() {
        quality = switch (quality == null ? "BALANCED" : quality) {
            case "LOW" -> "BALANCED";
            case "BALANCED" -> "HIGH";
            default -> "LOW";
        };
        save();
    }

    public void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(this, writer);
            }
        } catch (IOException exception) {
            System.err.println("[Shpak Visuals] Could not save config: " + exception.getMessage());
        }
    }

    public static ShpakVisualsConfig load() {
        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                ShpakVisualsConfig loaded = GSON.fromJson(reader, ShpakVisualsConfig.class);
                if (loaded != null) {
                    loaded.sanitize();
                    loaded.save();
                    return loaded;
                }
            } catch (Exception exception) {
                System.err.println("[Shpak Visuals] Config was unreadable; using defaults: " + exception.getMessage());
            }
        }
        ShpakVisualsConfig defaults = new ShpakVisualsConfig();
        defaults.save();
        return defaults;
    }

    private void sanitize() {
        if (presetSettings == null) presetSettings = new HashMap<>();

        // One-time upgrade from 0.1.0: select a more visible starting preset.
        if (configVersion < 2) {
            preset = VisualPreset.PULSE.name();
            PresetSettings pulse = presetSettings.computeIfAbsent(
                    VisualPreset.PULSE.name(), ignored -> PresetSettings.defaults(VisualPreset.PULSE));
            pulse.tintStrength = Math.max(pulse.tintStrength, 0.95f);
            pulse.fogDensity = Math.max(pulse.fogDensity, 0.36f);
            pulse.particleDensity = Math.max(pulse.particleDensity, 0.78f);
            configVersion = 2;
        }

        if (preset == null) preset = VisualPreset.PULSE.name();
        preset = selectedPreset().name();
        if (quality == null || !(quality.equals("LOW") || quality.equals("BALANCED") || quality.equals("HIGH"))) {
            quality = "BALANCED";
        }
        for (VisualPreset visualPreset : VisualPreset.values()) {
            presetSettings.computeIfAbsent(visualPreset.name(), ignored -> PresetSettings.defaults(visualPreset));
        }
        presetSettings.values().forEach(value -> {
            if (value != null) value.sanitize();
        });
    }

    public static final class PresetSettings {
        public float fogDensity;
        public float tintStrength;
        public float saturation;
        public float particleDensity;

        public PresetSettings() {
        }

        public static PresetSettings defaults(VisualPreset preset) {
            PresetSettings settings = new PresetSettings();
            settings.fogDensity = preset.defaultFogDensity;
            settings.tintStrength = preset.tintScale;
            settings.saturation = preset.defaultSaturation;
            settings.particleDensity = 0.78f;
            return settings;
        }

        public void sanitize() {
            fogDensity = clamp(fogDensity, 0.0f, 1.0f);
            tintStrength = clamp(tintStrength, 0.0f, 2.0f);
            saturation = clamp(saturation, 0.0f, 2.0f);
            particleDensity = clamp(particleDensity, 0.0f, 1.0f);
        }
    }

    public static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
