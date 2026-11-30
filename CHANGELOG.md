# Changelog

All notable changes to **Magic Storage** will be documented in this file.

## [0.1.0] - 2026-11-30

### Added
- Extensible `StorageContainerAdapter` and `StorageContainerRegistry` architecture with v1 `WoodenChestAdapter` (Regular Chests & Trapped Chests, single and double).
- Persistent, client-synced per-chest opt-in Data Attachment (`magic_storage:quick_stack_enabled`, default `false`) with automatic double-chest synchronization.
- Server-authoritative Terraria-style `QuickStackEngine` and `QuickStackService` (10-block default radius, exact item + component matching, partial-stack fill before empty slots, hotbar/armor/offhand protection, blocked-chest skip, and action-bar + sound feedback).
- Player Inventory **Quick Stack** button (Recipe Book-aware), Chest **Magic Storage: ON/OFF** opt-in toggle button, and remappable keybinds (`G` Quick Stack, `K` Settings).
- In-world 3D nearby chest highlighting via Minecraft 26.3 `Gizmos` with merged double-chest bounds.
- Live zero-restart JSON config (`config/magic_storage.json`), native Minecraft 26.3 Config Screen, optional Mod Menu integration, and `/magicstorage` commands.
- Automated 3-layer test suite (JUnit 5 unit tests, headless Server GameTests, Client GameTest with visual screenshots) and GitHub Actions CI.
