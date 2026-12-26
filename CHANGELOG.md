# Changelog

All notable changes to **Frost Clarity** will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2026-12-19

### Added
- Configurable powder-snow / frost screen overlay opacity (`0.0` to `1.0`, default `0.35`), skipping overlay rendering completely at `0.0`.
- Compact client-side freeze HUD indicator showing a severity-colored progress bar, freeze percentage, and deterministic `0.1s` time-to-damage / active freeze-damage warning when frozen ticks are above zero (respecting hidden HUD `F1` and spectator mode).
- Lightweight JSON configuration at `config/frostclarity.json` powered by Minecraft's bundled Gson with partial-JSON default preservation and defensive clamping (`overlayOpacity`, `hudEnabled`, `hudOffsetX`, `hudOffsetY`).
- Client-side `/frostclarity` Brigadier command (status display plus `opacity <0-100>`, `hud <on|off>`, `reload`, and `reset` subcommands) with localized chat feedback.
- Pure Java freeze state domain model (`FreezeStateCalculator`, `FreezeSnapshot`, `FreezeSeverity`) with JUnit 5 test coverage.
