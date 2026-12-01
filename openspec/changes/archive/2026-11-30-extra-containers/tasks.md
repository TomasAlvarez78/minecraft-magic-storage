# Tasks: Extra Containers (`v0.2.0`)

## 1. OpenSpec SDD Setup
- [x] 1.1 Tag `v0.1.0` on `main` and scaffold `openspec/changes/extra-containers/`
- [x] 1.2 Author `proposal.md`, delta specs (`chest-opt-in`, `config-and-commands`), `design.md`, and `tasks.md`
- [x] 1.3 Validate with `openspec validate extra-containers --strict`

## 2. Config & Commands
- [x] 2.1 Add `enableCopperChests`, `enableBarrels`, and `enableShulkerBoxes` (default `false`) to `MagicStorageConfig` and `MagicStorageConfigManager`
- [x] 2.2 Add `/magicstorage containers <copper_chests|barrels|shulker_boxes> <true|false>` and update `/magicstorage status`

## 3. Container Adapters & Registry
- [x] 3.1 Extend `StorageContainerAdapter` with `isEnabledInConfig` and `canAcceptItem`, and gate `StorageContainerRegistry` + `QuickStackService`
- [x] 3.2 Extract `AbstractChestAdapter` and implement `CopperChestAdapter`, `BarrelAdapter`, and `ShulkerBoxAdapter`

## 4. Client UI & Localization
- [x] 4.1 Reorganize `MagicStorageConfigScreen` into a compact 2-column layout with Copper Chest, Barrel, and Shulker Box toggles
- [x] 4.2 Add localization strings to `en_us.json`

## 5. Verification, Docs, Release & Archive
- [x] 5.1 Update unit tests (`./gradlew test`) for new config fields and v0.1.0 JSON compatibility
- [x] 5.2 Add Server GameTests (`./gradlew build`) for Copper Chest weathering/double-chest, Barrel surrounded Quick Stack, Shulker Box obstruction & anti-nesting, and non-destructive disabling
- [x] 5.3 Extend Client GameTest (`./gradlew runClientGameTest`) with extra container highlight, ShulkerBoxScreen toggle, and updated Config Screen screenshots; inspect all PNGs
- [x] 5.4 Bump version to `0.2.0`, update `README.md` & `CHANGELOG.md`, archive OpenSpec change, commit & tag `v0.2.0`, and deploy via `./gradlew deployToPrism`
