# MCSplit — Fabric 1.20.1

<img src="icon.png" alt="MCSplit icon" width="128">

**Version 1.0.1 · Minecraft 1.20.1 · Fabric · Author: O_O**

Control up to 8 persistent player bodies with one Minecraft account. Switch with Right Alt and keep separate inventories, positions and equipment.

## Installation and controls

Install Minecraft **1.20.1**, **Java 17 or newer**, **Fabric Loader 0.16.14+**, and Fabric API for 1.20.1. Put `mcsplit-mc1.20.1-1.0.1.jar` in `mods` and remove the previous MCSplit JAR. Multiplayer needs MCSplit and Fabric API on the Fabric server too; single-player uses the integrated server.

Open **Escape → MCSplit**, set **Players** to 1–8 and press **Apply player settings**. The count includes your active player. **Right Alt** switches to the next body. Choose another **Switch key**, enable **Require Left Alt**, or bind Left Alt alone. Numbered buttons select a body directly; hover to see its name. **HUD** shows the active body. **Idle body damage** is off by default.

Each body keeps its own position, dimension, inventory, armor, offhand items, ender chest, health, hunger, experience, status effects and respawn point. New bodies start with empty inventories at your position. Reducing the count archives unused slots; increasing it restores them. Bodies disappear on logout and return on reconnect.

## Optional equipment mods

| Mod | Version | Dependencies |
| --- | --- | --- |
| Trinkets | 3.7.2 | Cardinal Components API 5.2.0, bundled by Trinkets |
| Accessories, Fabric | 1.0.0-beta.49+1.20.1 | Cloth Config 11.1.136+fabric |
| Curios Fabric Port (Unofficial) | 1.1.9+1.20.1 | Trinkets 3.7.2 |

Trinkets and Accessories inventories are stored separately per body, including item NBT and slot modifiers. Equipment hooks remove old attribute effects and apply the target body's effects. Empty bodies receive empty equipment inventories. The Accessories Trinkets compatibility layer uses Accessories storage.

The 1.20.1 Curios integration targets [Curios Fabric Port (Unofficial)](https://www.curseforge.com/minecraft/mc-mods/curios-fabric-port-unofficial/files/10063494). It stores functional items in Trinkets; MCSplit also saves its separate cosmetics and render preferences. This is a different implementation from Curios Fabric 9.7.1 on the 1.21.1 branch. Forge/NeoForge JARs cannot be loaded by this Fabric mod. Equipment dependencies are not bundled. Changing equipment backends after creating a world is not a tested migration path.

## Behavior and saves

MCSplit transfers the selected body's state onto your authenticated player and leaves the previous body behind as a server-owned player entity. It does not create additional licensed accounts or independent connections. Servers can keep `online-mode=true`. No additional Microsoft accounts or passwords are needed.

Authentication, UUID, account name, chat identity, permissions, advancements, statistics and item cooldowns remain shared with the real account. Inactive bodies use their own names in the world and player list; the active alias appears in the menu and HUD. Other players only need MCSplit to control their own extra bodies; equipment mods retain their own client/server requirements.

Switching requires a living, awake player outside a vehicle, with no pending dimension transition. Idle bodies remain subject to world physics and can pick up items. They respawn using valid respawn points or the overworld spawn, honoring `keepInventory` and preserving their ender chests. Hardcore is not supported. Increasing a group's size is limited to 32 extra active bodies across the server; login restoration is not subject to that hard cap.

Body data is stored in `<world>/mcsplit/<account-uuid>.dat`, with the previous file retained as `.bak`. Client settings are in `config/mcsplit-client.json`. State is saved every 10 seconds, on changes, disconnects and shutdown. Minecraft player data remains authoritative for the active body. A crash during a switch or save can roll back state because the two save systems are not one transaction.

Back up important worlds before updating. Keep separate worlds for different Minecraft versions. This port does not convert 1.21.1 worlds or body snapshots to 1.20.1.

## Versions and development

This branch is **fabric-1.20.1**. The existing version stays on [fabric-1.21.1](https://github.com/niceguyyk/MCSplit/tree/fabric-1.21.1). See [VERSIONING.md](VERSIONING.md) for separate branches, working folders and release archives.

Use **JDK 25** to run Gradle and **JDK 17** for the game/compiler toolchain. The mod targets Java 17. Gradle 9.7.0 and Loom 1.18.4 are pinned. Run `./build.ps1` to build, then `python scripts/package_release.py` to generate the installable mod, complete source ZIP, sources JAR, distribution ZIP and checksums. Output: `build/libs/mcsplit-mc1.20.1-1.0.1.jar`.

For integration tests, prepare `run-smoke/eula.txt` after reviewing the [Minecraft EULA](https://www.minecraft.net/eula), and set it to `eula=true`. The isolated server uses port 25579 and stops automatically.

```powershell
.\build.ps1 -SmokeTest
.\build.ps1 -SmokeTest -Accessories
.\build.ps1 -SmokeTest -Trinkets
.\build.ps1 -SmokeTest -Accessories -Trinkets
.\build.ps1 -SmokeTest -Curios
.\build.ps1 -SmokeTest -Curios -Accessories
```

Tests cover switching, inventory and ender-chest isolation, health, hunger, experience, dimensions, save/reload, logout cleanup, idle-body respawn, respawn points and `keepInventory`. Equipment checks cover item NBT, empty bodies, modifiers, cosmetics and render preferences. Result: `run-smoke/smoke-result.txt`. Test classes and resources are excluded from the installable mod.

For a development client, create a 1.20.1 world named `MCSplitTest` under `run/saves`, then run `.\build.ps1 -ClientTest`. Use a separate test world, not a production save.

GitHub Actions runs the version branch's server matrix. Matching `v<mod-version>-mc1.20.1` tags publish the release after successful checks.

[MIT](LICENSE) · Copyright 2026 O_O. Optional integrations retain their own licenses. [German documentation](README.de.md).
