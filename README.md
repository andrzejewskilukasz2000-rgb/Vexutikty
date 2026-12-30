# Vex Utility

A client-side Fabric utility mod for Minecraft **1.21.11**.

## Current features

- Open the clean utility menu with **Right Alt**.
- Toggle the ESP module.
- Highlight loaded player entities with a colored bounding-box outline.
- Toggle Auto Crystal in singleplayer while holding right-click with an End Crystal in the main hand.
- Adjust Auto Crystal break/place attempts from 1 to 20 per second.
- Cycle through Violet, Cyan, Mint, Pink, Gold, and White.
- Adjust outline width.
- Save settings to `config/vexutility.json`.

## Build

Requirements:
- Java 21
- Gradle 9.2.1 or newer

Run:

```bash
gradle build
```

The mod JAR will be in `build/libs/`.

## Notes

The Highlighter only works with player entities currently loaded by the client. It does not discover entities in unloaded chunks or retrieve hidden server-side entities. The client refreshes its player snapshot every four ticks to avoid scanning the entity list on every rendered frame. Auto Crystal is disabled outside an integrated singleplayer world and uses vanilla client input methods rather than manually constructing interaction packets.

## Version targets

- Minecraft 1.21.11
- Fabric Loader 0.18.1
- Fabric API 0.141.1+1.21.11
- Fabric Loom 1.14.10
- Java 21
