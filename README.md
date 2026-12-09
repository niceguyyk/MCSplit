# MCSplit

<img src="icon.png" alt="MCSplit icon" width="128">

**Version 1.0.1 · Minecraft 1.21.1 · Fabric · Author: O_O**

Control up to 8 persistent player bodies with one Minecraft account. Switch instantly with Right Alt, keep separate inventories, positions and equipment, and configure everything from the pause menu. Supports Accessories, Curios Fabric and Trinkets. Multiplayer servers need the mod too.

## Features

- **Pause menu → MCSplit:** choose 1–8 bodies, including your active player.
- **Right Alt** switches to the next body. Choose another key, require Left Alt as a modifier, or bind Left Alt alone.
- Separate positions, dimensions, inventories, armor, offhand items, ender chests, health, hunger, experience, status effects and respawn points.
- Optional Accessories, Curios Fabric and Trinkets integration for functional equipment, cosmetic slots and rendering preferences.
- Random names for extra bodies, an optional active-body HUD, and configurable idle-body damage.
- Per-world, per-account persistence. Extra bodies disappear when their owner disconnects and return on reconnect.
- Reducing the body count archives unused slots; increasing it restores their saved contents.

## Installation

1. Install Minecraft **Java Edition 1.21.1**, **Java 21**, Fabric Loader **0.16.14+**, and Fabric API for 1.21.1.
2. Put `mcsplit-1.0.1.jar` in your `mods` folder. Remove older MCSplit JARs.
3. For multiplayer, install MCSplit and Fabric API on the **Fabric server** as well. Single-player uses the integrated server automatically.
4. Keep any installed equipment mods and their normal dependencies. MCSplit does not bundle them.

The server can keep `online-mode=true`. No additional Microsoft accounts or passwords are required. Other players do not need MCSplit unless they want to control their own extra bodies; equipment mods still follow their own client/server requirements.

Open **Escape → MCSplit**, set **Players**, and press **Apply player settings**. New bodies start at your position with empty inventories. Use Right Alt, the switch button, or the numbered body buttons to change control. Hover a body button to see its name.

## How it works

MCSplit transfers the selected body's state onto your authenticated player and leaves the previous body behind as a server-owned player entity. Idle bodies do not act on their own, but remain subject to world physics and can pick up items. Idle damage is disabled by default; the controlled body follows normal game rules.

This does not create additional licensed accounts. Authentication, UUID, account name, chat identity, permissions, advancements, statistics and item cooldowns remain shared with the real account. The selected body's alias appears in the MCSplit menu and HUD; inactive bodies use their own names in the world and player list.

Switching requires a living, awake player outside a vehicle, with no pending dimension transition. Hardcore is not supported. At most 32 extra active bodies may be allocated across the server when increasing a group's size; restoring existing groups on login is not subject to a hard global cap.

## Equipment compatibility

Tested with:

| Integration | Version | Dependencies used |
| --- | --- | --- |
| Trinkets | 3.10.0 | Cardinal Components API 6.1.0 (included by Trinkets) |
| Accessories, Fabric | 1.1.0-beta.54+1.21.1 | owo-lib 0.12.15.4+1.21 |
| Curios Fabric | 9.7.1+1.21.1 | Gemini 1.0.6, Fabric Loader 0.19.5 |

Without Curios Fabric, native Trinkets inventories are saved independently, including item components, slot modifiers and equipment attribute effects. Snapshots from older MCSplit versions also restore Trinkets data from Cardinal Components. When using the Accessories Trinkets compatibility layer, its slots use the Accessories integration.

When Curios Fabric is installed, MCSplit saves its shared inventory, including any mapped Accessories and Trinkets slots, once. Older MCSplit snapshots can load their saved Accessories attachments or Curios components. Existing duplicated items from older versions are not automatically deleted. Changing equipment backends after creating a world is not a tested migration path.

**Known upstream limitation:** directly writing slots through the Accessories facade in the Curios Fabric 9.7.1 bridge can throw a `ClassCastException`. MCSplit's combined tests use the canonical Curios inventory. General compatibility between third-party mods is not guaranteed. This Fabric mod does not load Forge or NeoForge Curios JARs.

## Saving

Body data lives in `<world>/mcsplit/<account-uuid>.dat`, with the previous version kept as `.bak`. Client settings are stored in `config/mcsplit-client.json`. State is saved every 10 seconds, on changes, disconnects and server shutdown.

Minecraft's normal player data remains authoritative for the active body. The two save systems do not form one transaction, so a crash during a switch or save can roll back state. Back up important worlds before installing or updating the mod.

## Building from source

Use **JDK 25** to run Gradle and install **JDK 21** for the Minecraft toolchain. The produced mod targets Java 21. Gradle 9.7.0 and Loom 1.18.4 are pinned in this repository.

```powershell
.\build.ps1
```

Or set `JAVA_HOME` to JDK 25 and run `./gradlew build` (`gradlew.bat build` on Windows). Output: `build/libs/mcsplit-1.0.1.jar`. The `-sources.jar` contains source code and is not an installable mod. To assemble the distribution and complete source archive, run `python scripts/package_release.py` after building.

## Validation

For the isolated test server, review the [Minecraft EULA](https://www.minecraft.net/eula) and prepare `run-smoke/eula.txt` with `eula=true`. It uses port 25579 and stops automatically.

```powershell
.\build.ps1 -SmokeTest
.\build.ps1 -SmokeTest -Accessories
.\build.ps1 -SmokeTest -Curios
.\build.ps1 -SmokeTest -Accessories -Curios
.\build.ps1 -SmokeTest -Trinkets
.\build.ps1 -SmokeTest -Trinkets -Accessories
.\build.ps1 -SmokeTest -Trinkets -Curios
```

The integration suite checks world entities, inventory isolation, ender chests, health, hunger, experience, dimension switching, save/reload, disconnect cleanup, legacy equipment snapshots, functional/cosmetic slots, item components, render flags, and native Trinkets attribute and slot modifiers. Result: `run-smoke/smoke-result.txt`.

The previous development client started successfully with its integrated server. Visual equipment rendering, a full interactive menu/keybinding pass, and two full clients connected to a dedicated online-mode server have not been verified. Tests are excluded from the release mod.

GitHub Actions runs the server matrix and publishes release assets when a matching `v*` tag is pushed.

## License and documentation

[MIT](LICENSE) · Copyright 2026 O_O. See [README.de.md](README.de.md) for German documentation and additional details. Optional integrations retain their own licenses.
