# Proposal: Extra Containers (`Copper Chests`, `Barrels`, `Shulker Boxes`)

## Why

Players frequently organize Minecraft bases using Copper Chests (all weathering and waxed variants), Barrels (compact storage that opens under solid blocks), and Shulker Boxes in addition to wooden chests. Magic Storage v1 established an extensible `StorageContainerAdapter` registry specifically so these container families can be added cleanly as optional, configurable adapters without changing core Quick Stack, opt-in persistence, or 3D highlighting mechanics.

## What Changes

- Register three new `StorageContainerAdapter` implementations:
  - **Copper Chests** (`CopperChestAdapter`): all 8 unwaxed and waxed weathering variants, single and double chests, preserving opt-in state across weathering/waxing transitions.
  - **Barrels** (`BarrelAdapter`): single-block barrels that remain accessible even when surrounded by solid blocks.
  - **Shulker Boxes** (`ShulkerBoxAdapter`): all 17 undyed and dyed variants with vanilla-exact directional lid-obstruction checks and anti-nesting item validation.
- Keep all three new container families **disabled by default** in `config/magic_storage.json` (`enableCopperChests`, `enableBarrels`, `enableShulkerBoxes`), exposing live toggles in the Settings screen (reorganized into a compact 2-column layout) and `/magicstorage containers <type> <true|false>`.
- Preserve saved per-block opt-in flags on disk when a container type is disabled in Settings so re-enabling restores previously opted-in containers automatically.

## Capabilities

### New Capabilities
- None.

### Modified Capabilities
- `chest-opt-in`: Expand supported container scope from wooden chests only to include configurable Copper Chests, Barrels, and Shulker Boxes (disabled by default in Settings), with weathering preservation, directional shulker obstruction, and anti-nesting rules.
- `config-and-commands`: Add live per-container-type toggles to `config/magic_storage.json`, the native 2-column Settings screen, and `/magicstorage containers` commands.

## Impact

- Zero new Mixins; all container discovery, UI button injection, Quick Stack scanning, and 3D highlighting route through `StorageContainerRegistry.findAdapter(...)` gated by `adapter.isEnabledInConfig(config)`.
- Backward-compatible with `v0.1.0` `config/magic_storage.json` files (missing container toggles default cleanly to `false`).
- Bumps mod version to `0.2.0`.
