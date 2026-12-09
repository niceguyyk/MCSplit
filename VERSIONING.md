# Version management

Each Minecraft version has its own branch and working folder:

| Minecraft | Branch | Local folder |
| --- | --- | --- |
| 1.20.1 | [fabric-1.20.1](https://github.com/niceguyyk/MCSplit/tree/fabric-1.20.1) | `MCSplit-Versions/1.20.1` |
| 1.21.1 | [fabric-1.21.1](https://github.com/niceguyyk/MCSplit/tree/fabric-1.21.1) | `MCSplit-Versions/1.21.1` |

New Minecraft targets receive another `fabric-<minecraft-version>` branch and a separate checkout. Development and test worlds stay inside that checkout. Do not copy saves between Minecraft targets or downgrade a newer world to an older Minecraft version.

New release tags use `v<mod-version>-mc<minecraft-version>`, for example `v1.0.1-mc1.20.1`. Existing tags and releases remain available. Release files include the Minecraft target in their names. The local archive uses `MCSplit-Versions/releases/<minecraft-version>/<mod-version>` and retains the installable mod, complete source ZIP and checksums for every release.

The original project folder remains the 1.21.1 checkout. The folders under `MCSplit-Versions` link to the corresponding checkouts, so edits appear in the correct branch without maintaining duplicate working copies. Archived release files are separate copies.
