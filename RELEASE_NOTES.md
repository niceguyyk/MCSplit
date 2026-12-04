# MCSplit 1.0.0

First public release by **O_O** for **Minecraft 1.21.1 / Fabric**.

- Control up to 8 persistent player bodies with one authenticated account.
- Open MCSplit from the pause menu to change body count, idle damage, HUD and key settings.
- Switch with Right Alt by default; optional Left Alt modifier and Left Alt-only binding.
- Separate inventories, ender chests, positions, dimensions, health, hunger, experience and equipment.
- Optional Accessories and Curios Fabric support, including cosmetic slots and rendering preferences.
- Save/reload support, archived unused body slots and disconnect cleanup.

Install `mcsplit-1.0.0.jar` with Fabric API on the client and on the Fabric server for multiplayer. Java 21 is required. Existing equipment mods keep their normal dependencies; Curios Fabric 9.7.1 requires Fabric Loader 0.19.5 and Gemini 1.0.6.

Authentication, UUID, chat identity, permissions, advancements, statistics and item cooldowns remain tied to the real account. This does not create additional licensed Minecraft accounts.

The existing server integration matrix passed without equipment mods, with Accessories, with Curios Fabric and with both. Version/author metadata and the final release packaging were validated locally. Visual client equipment rendering remains unverified. A separate Curios Fabric Accessories-facade API issue is documented in the README. Back up important worlds before updating.

Assets include the installable mod, a sources JAR, a complete source ZIP, a distribution ZIP and checksums. GitHub also provides source archives for the release tag.
