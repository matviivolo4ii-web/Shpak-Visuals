# Shpak Visuals

![Minecraft](https://img.shields.io/badge/Minecraft-1.21.4-3C8527?logo=minecraft&logoColor=white)
![Fabric](https://img.shields.io/badge/Loader-Fabric-DDBB72)
![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)

Shpak Visuals is a client-side visual enhancement mod for Minecraft Java Edition 1.21.4. Its controls live inside Minecraft, while its effects are applied to the actual rendered world.

## Current status

This repository contains the first development build (`0.1.0`). The current implementation is a rendering foundation, not a complete shader pack.

### Implemented

- Eight editable presets: **Pulse**, **Shpak Cinematic**, **Crystal**, **Midnight**, **Aurora**, **Nature**, **Neon Dreams** and **Vanilla+**.
- Real-time fog colour grading which retains the current vanilla biome/weather colour as its base.
- A restrained warm tint at Overworld sunrise and sunset.
- Adjustable terrain fog range in the actual Minecraft fog renderer.
- Ambient particles spawned in the live client world, with dimension-aware particle choices.
- Low, Balanced and High particle quality settings.
- Separate tint, fog, saturation and particle density values for each preset.
- Persistent settings in `config/shpak-visuals.json`.
- Native in-game settings screen, opened with **Right Shift**.

### Planned rendering modules

- Dedicated sky rendering and smooth day/night gradients.
- Post-processing pipeline for bloom and colour grading.
- Custom cloud rendering and atmospheric light shafts.
- Water surface, underwater fog and reflection improvements.
- Biome-aware weather, wind and cave atmosphere.
- Expanded particle styles and per-module performance controls.

These planned modules are not presented as implemented until they render in the actual game.

## Requirements

- Minecraft Java Edition **1.21.4**
- Java **21**
- Fabric Loader **0.16.9 or newer**
- Fabric API for Minecraft 1.21.4

The mod is client-side and does not need to be installed on a dedicated server.

## Build locally

Install Java 21 and Gradle 8.11.1, then run from the repository root:

```bash
gradle build
```

The mod JAR is written to `build/libs/`. The first build downloads Minecraft and Fabric dependencies, so it needs an internet connection.

## Automatic builds

GitHub Actions builds the project on pushes, pull requests and manual workflow runs. Download the **shpak-visuals** artifact from the successful workflow run to get the compiled JAR.

## Install

1. Install Fabric Loader for Minecraft 1.21.4.
2. Download the compiled Shpak Visuals JAR and a matching Fabric API JAR.
3. Place both JAR files in the Minecraft `mods` folder.
4. Launch the Fabric 1.21.4 profile and enter a world.
5. Press **Right Shift** to open Shpak Visuals.

## Compatibility note

Compatibility with Sodium, Iris and other renderer replacements has not yet been tested. Back up important worlds before testing development builds.

## License

MIT. See [LICENSE](LICENSE).
