# Proposal: Quick Stack v1 (`magic_storage`)

## Why

Managing inventory in Minecraft requires manually opening every storage chest and moving matching items one by one. Terraria solves this with one-click **Quick Stack to Nearby Chests**, which deposits inventory items into nearby chests that already hold the same items. Bringing this ergonomics into Minecraft 26.3 — enhanced with explicit per-chest opt-in control and in-world radius highlighting — lets players organize storage effortlessly without accidentally dumping items into arbitrary decorative or off-limits chests.

## What Changes

Introduce **Magic Storage v1** for Minecraft Java Edition 26.3 (Fabric) built on an extensible container-adapter registry:

- **Per-Chest Opt-In (`chest-opt-in`)**: Supported chests (Regular Chests and Trapped Chests, single and double) start disabled by default and can be toggled ON/OFF via a persistent, client-synced attachment.
- **Terraria Quick Stack Engine (`quick-stack-engine`)**: One action scans nearby opted-in, unblocked chests within a configurable radius (default 10 blocks), matches inventory items by exact item + data components, fills partial stacks first then empty slots in matching chests, and protects hotbar/armor/offhand by default.
- **Inventory & Chest UI (`inventory-and-chest-ui`)**: Adds a Quick Stack button inside the player inventory screen (Recipe Book-aware), an opt-in toggle button inside supported chest screens, and remappable keybinds (`G` for Quick Stack, `K` for Settings).
- **Nearby Chest Highlighting (`chest-highlighting`)**: Continuously highlights opted-in chests inside the player's Quick Stack radius in 3D world space (with merged double-chest bounds), toggleable in settings.
- **Live Config & Commands (`config-and-commands`)**: Provides zero-restart JSON config (`config/magic_storage.json`), a native 26.3 settings screen (with optional Mod Menu support), and `/magicstorage` commands.

## Capabilities

### New Capabilities
- `chest-opt-in`: Persistent per-chest opt-in state (default OFF) with double-chest synchronization and an extensible container-adapter registry.
- `quick-stack-engine`: Server-authoritative Terraria-style Quick Stack matching, stacking, radius scanning, and feedback rules.
- `inventory-and-chest-ui`: Player inventory Quick Stack button, chest opt-in toggle button, and remappable keybinds.
- `chest-highlighting`: Client-side 3D world highlighting for opted-in chests within the configured Quick Stack radius.
- `config-and-commands`: Zero-restart JSON configuration, native in-game config screen, optional Mod Menu integration, and `/magicstorage` commands.

### Modified Capabilities
- None (initial release).

## Impact

- New Fabric 26.3 mod (`magic_storage`) with split common/client source sets, zero intrusive logic mixins (only a read-only screen bounds accessor), and full 3-layer test coverage (JUnit 5, Server GameTests, Client GameTests with screenshot verification).
- Extensible `StorageContainerAdapter` abstraction allows future OpenSpec changes to add Copper Chests, Barrels, or Shulker Boxes without modifying core Quick Stack, highlighting, or opt-in logic.
