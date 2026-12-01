# Changelog

All notable changes to **Magic Storage** will be documented in this file.

## [0.2.0] - 2026-11-30

### Added
- Configurable support for three additional container families (all **disabled by default** in Settings, non-destructive when toggled OFF/ON):
  - **Copper Chests** (`CopperChestAdapter`): all 8 unwaxed & waxed weathering variants, single and double chests, preserving opt-in state across weathering/waxing transitions.
  - **Barrels** (`BarrelAdapter`): unobstructed single-block storage even when surrounded by solid blocks.
  - **Shulker Boxes** (`ShulkerBoxAdapter`): all 17 undyed and dyed variants, `ShulkerBoxScreen` opt-in button, vanilla-exact directional lid obstruction checks, and anti-nesting protection.
- Shared `AbstractChestAdapter` base class and `isEnabledInConfig` / `canAcceptItem` hooks on `StorageContainerAdapter`.
- Compact 2-column layout in `MagicStorageConfigScreen` displaying live toggles for Copper Chests, Barrels, and Shulker Boxes alongside existing settings.
- `/magicstorage containers <copper_chests|barrels|shulker_boxes> <true|false>` commands and expanded `/magicstorage status` output.
- Expanded unit tests (including `v0.1.0` JSON compatibility), 4 new Server GameTests (11 total), and Client GameTest visual verification for `ShulkerBoxScreen` and extra container 3D highlights.

## [0.1.0] - 2026-11-30

### Added
- Extensible `StorageContainerAdapter` and `StorageContainerRegistry` architecture with v1 `WoodenChestAdapter` (Regular Chests & Trapped Chests, single and double).
- Persistent, client-synced per-chest opt-in Data Attachment (`magic_storage:quick_stack_enabled`, default `false`) with automatic double-chest synchronization.
- Server-authoritative Terraria-style `QuickStackEngine` and `QuickStackService` (10-block default radius, exact item + component matching, partial-stack fill before empty slots, hotbar/armor/offhand protection, blocked-chest skip, and action-bar + sound feedback).
- Player Inventory **Quick Stack** button (Recipe Book-aware), Chest **Magic Storage: ON/OFF** opt-in toggle button, and remappable keybinds (`G` Quick Stack, `K` Settings).
- In-world 3D nearby chest highlighting via Minecraft 26.3 `Gizmos` with merged double-chest bounds.
- Live zero-restart JSON config (`config/magic_storage.json`), native Minecraft 26.3 Config Screen, optional Mod Menu integration, and `/magicstorage` commands.
- Automated 3-layer test suite (JUnit 5 unit tests, headless Server GameTests, Client GameTest with visual screenshots) and GitHub Actions CI.
