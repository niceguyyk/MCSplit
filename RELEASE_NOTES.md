# MCSplit 1.0.1

- Add optional Trinkets 3.10.0 support. Each body keeps its own equipped items and item components.
- Restore equipment callbacks, attribute effects and slot modifiers when switching bodies.
- Restore Trinkets data from older MCSplit snapshots.
- Keep native Trinkets inventories separate alongside Accessories; use the shared inventory when Curios Fabric bridges the slots.
- Extend the server integration tests and GitHub Actions compatibility matrix.

Replace the previous MCSplit JAR with `mcsplit-1.0.1.jar` on the client and server. Keep Trinkets and its normal dependencies installed. Java 21 and Fabric API are required.

The server tests cover empty bodies, legacy snapshots, item components, attribute isolation, dimension changes and save/reload. Visual client rendering remains unverified.

Author: **O_O**.
