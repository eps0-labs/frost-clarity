# Frost Clarity

A lightweight, client-side Fabric mod for **Minecraft 26.4** that makes freezing visibility comfortable without removing freeze awareness.

## Features (v1.0.0)
- **Configurable Frost Overlay Opacity**: Scale the powder-snow / frost vignette overlay from `0%` to `100%` (default `35%`). Setting opacity to `0%` skips overlay rendering completely.
- **Compact Freeze HUD Indicator**: Displays a clean progress bar, freeze percentage, and time-to-damage indicator only while your player has frozen ticks (`> 0`), respecting hidden HUD (`F1`).
- **Zero Extra Dependencies**: Uses Minecraft's bundled `Gson` for configuration (`config/frostclarity.json`) and standard Fabric API HUD & client command hooks.

## Commands
All commands run strictly client-side:
- `/frostclarity` — Display current active settings (overlay opacity, HUD state, and HUD offsets).
- `/frostclarity opacity <0-100>` — Set frost overlay opacity percentage.
- `/frostclarity hud <on|off>` — Toggle the compact freeze HUD indicator.
- `/frostclarity reload` — Reload `config/frostclarity.json` from disk.
- `/frostclarity reset` — Restore default configuration values.

## Configuration (`config/frostclarity.json`)
```json
{
  "overlayOpacity": 0.35,
  "hudEnabled": true,
  "hudOffsetX": 0,
  "hudOffsetY": 0
}
```
Out-of-range or invalid values are safely clamped/defaulted on load.

## Requirements
- Minecraft `26.4`
- Fabric Loader `>=0.20.1`
- Fabric API for `26.4`
- Java `25`

## Building from Source
```bash
./gradlew test build
```
Built jars are written to `build/libs/`.

## License
MIT License — Copyright (c) 2026 EpsilonZero Labs. See [LICENSE](LICENSE).
