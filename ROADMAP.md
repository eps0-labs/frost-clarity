# Roadmap

## v1.0.0 (Current MVP)
- Configurable frost overlay opacity (`0%–100%`, skip render at `0%`).
- Compact client-side freeze HUD indicator visible only while freezing (`ticksFrozen > 0`).
- Bundled Gson config (`config/frostclarity.json`) with defensive clamping and `hudOffsetX` / `hudOffsetY`.
- Client-side `/frostclarity` command (`opacity`, `hud`, `reload`, `reset`).

## v1.1.0 (Planned)
- Optional **Mod Menu** + lightweight config screen integration (keeping base mod zero-dependency).
- Configurable HUD anchor presets (top-center, bottom-center, left/right side) and color themes.
- Optional audio/visual alert cue when crossing into full freeze damage.
- Additional community language translations beyond `en_us`.
