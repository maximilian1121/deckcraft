# DeckCraft

[![License: MIT](https://img.shields.io/badge/license-MIT-blue?style=flat-square&logo=github)](LICENSE)
[![Modrinth Downloads](https://img.shields.io/modrinth/dt/P7dR8mSH?label=Fabric%20API&color=1bd96a&logo=modrinth&style=flat-square)](https://modrinth.com/mod/fabric-api)
[![Fabric](https://img.shields.io/badge/loader-Fabric-ff6647?style=flat-square&logo=java&logoColor=white)](https://fabricmc.net/)
[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1%20%7C%201.21.11%20%7C%2026.2-green?style=flat-square&logo=minecraft&logoColor=white)](https://www.minecraft.net/)
[![Java](https://img.shields.io/badge/Java-17%20%7C%2021%20%7C%2025-orange?style=flat-square&logo=openjdk&logoColor=white)](https://adoptium.net/)
[![Stonecutter](https://img.shields.io/badge/build-Stonecutter-yellow?style=flat-square)](https://github.com/kikugie/stonecutter)

A client-side Fabric mod for Minecraft that adds Steam Deck-friendly HUD widgets — battery percentage and Steam friend counts.

## Features

- **Battery Widget** — Displays your battery level as a color-coded bar (red → yellow → green) with a charging indicator. Reads directly from Linux sysfs (`/sys/class/power_supply/`), cached every 2.5s to avoid excessive I/O.
- **Steam Friends Widget** — Shows online, away, and offline friend counts using the Steamworks API. Updates in real-time via Steamworks callbacks.
- **Drag-and-Drop Positioning** — Both widgets can be repositioned anywhere on screen through an in-game positioner UI. Positions are stored as relative coordinates (0.0–1.0) so they scale across resolutions.
- **In-Game Config** — Configure everything through Mod Menu using YACL v3. Toggle widgets, choose which friend statuses to show, and set the Steam App ID.

## Supported Versions

| Minecraft | Loader | Java |
|-----------|--------|------|
| 1.21.1 | Fabric | 21 |
| 1.21.11 | Fabric | 21 |
| 26.2 | Fabric | 25 |

Built with [Stonecutter](https://github.com/kikugie/stonecutter) for cross-version support.

## Dependencies

- [Fabric Loader](https://fabricmc.net/) ≥ 0.17
- [Fabric API](https://modrinth.com/mod/fabric-api)
- [Mod Menu](https://modrinth.com/mod/modmenu)
- [Yet Another Config Lib (YACL) v3](https://modrinth.com/mod/yacl)

Steamworks4j and its LWJGL3 native loader are bundled in the JAR.

## Building

```bash
git clone <repo-url>
cd DeckCraft
./gradlew build
```

Output JARs are in `build/libs/`.

To switch the active Minecraft version, edit the `stonecutter active` line in `stonecutter.gradle.kts`.

## Configuration

Config file: `config/deckcraft_config.json5`

| Option | Default | Description |
|--------|---------|-------------|
| `battery_widget` | `true` | Enable/disable the battery widget |
| `battery_widget_position` | `x=1.0, y=0.0` | Widget screen position |
| `friend_counts` | `true` | Enable/disable the friend count widget |
| `friend_counts_position` | `x=1.0, y=0.087` | Widget screen position |
| `online_friends` | `true` | Show online friend count |
| `away_friends` | `false` | Show away friend count |
| `offline_friends` | `false` | Show offline friend count |
| `steam_appid` | `480` | Steam App ID (480 = Spacewar test app) |

## Steam App ID

The mod writes a `steam_appid.txt` file to your Minecraft game directory. The default is **480** (Spacewar). Change this in the config if you need a different App ID for Steamworks to connect.

## License

[MIT](LICENSE)
