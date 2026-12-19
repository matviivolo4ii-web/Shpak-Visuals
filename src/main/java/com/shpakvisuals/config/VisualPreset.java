package com.shpakvisuals.config;

/**
 * The preset tint is deliberately subtle: it grades the real world fog colour
 * rather than replacing Minecraft's world renderer with a screenshot-like overlay.
 */
public enum VisualPreset {
    PULSE("Pulse", 0.34f, 0.68f, 0.92f, 0.95f, 0.16f, 1.10f),
    SHPAK_CINEMATIC("Shpak Cinematic", 0.92f, 0.57f, 0.36f, 1.00f, 0.24f, 1.04f),
    CRYSTAL("Crystal", 0.62f, 0.84f, 0.94f, 0.72f, 0.10f, 1.08f),
    MIDNIGHT("Midnight", 0.34f, 0.38f, 0.78f, 0.88f, 0.22f, 0.92f),
    AURORA("Aurora", 0.32f, 0.78f, 0.72f, 1.00f, 0.20f, 1.16f),
    NATURE("Nature", 0.47f, 0.72f, 0.42f, 0.78f, 0.12f, 1.03f),
    NEON_DREAMS("Neon Dreams", 0.76f, 0.39f, 0.88f, 1.00f, 0.20f, 1.22f),
    VANILLA_PLUS("Vanilla+", 0.66f, 0.72f, 0.76f, 0.48f, 0.07f, 1.02f);

    private final String displayName;
    public final float red;
    public final float green;
    public final float blue;
    public final float tintScale;
    public final float defaultFogDensity;
    public final float defaultSaturation;

    VisualPreset(String displayName, float red, float green, float blue,
                 float tintScale, float defaultFogDensity, float defaultSaturation) {
        this.displayName = displayName;
        this.red = red;
        this.green = green;
        this.blue = blue;
        this.tintScale = tintScale;
        this.defaultFogDensity = defaultFogDensity;
        this.defaultSaturation = defaultSaturation;
    }

    public String displayName() {
        return displayName;
    }

    public VisualPreset next() {
        VisualPreset[] values = values();
        return values[(ordinal() + 1) % values.length];
    }

    public VisualPreset previous() {
        VisualPreset[] values = values();
        return values[(ordinal() - 1 + values.length) % values.length];
    }

    public static VisualPreset fromId(String id) {
        if (id == null) return SHPAK_CINEMATIC;
        try {
            return valueOf(id);
        } catch (IllegalArgumentException ignored) {
            return SHPAK_CINEMATIC;
        }
    }
}
