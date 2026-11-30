# Tasks: Quick Stack v1 (`magic_storage`)

## 1. Workspace, OpenSpec SDD & Fabric 26.3 Bootstrap
- [x] 1.1 Initialize Git, `.sdkmanrc` (JDK 25), `.gitignore`, and official Fabric 26.3 Gradle wrapper & `build.gradle` (`splitEnvironmentSourceSets`, JUnit 5, Server/Client GameTests, optional Mod Menu, portable `deployToPrism`)
- [x] 1.2 Initialize OpenSpec (`openspec init`) and author `proposal.md`, 5 capability specs, `design.md`, and `tasks.md`
- [x] 1.3 Validate OpenSpec artifacts with `openspec validate quick-stack-v1 --strict`

## 2. Live Configuration & `/magicstorage` Commands
- [x] 2.1 Implement `MagicStorageConfig` (`radius`, `excludeHotbar`, `highlightEnabled`, `highlightColorRgb`, `playFeedbackSound`, `defaults()`, `copy()`, `sanitize()`) and `MagicStorageConfigManager` (Gson load/save)
- [x] 2.2 Implement `/magicstorage` command suite (`status`, `radius`, `excludeHotbar`, `highlight`, `quickstack`, `reset`)

## 3. Extensible Storage Adapter Registry, Per-Chest Opt-In & Open-Container Tracking
- [x] 3.1 Implement `StorageContainerAdapter`, `StorageContainerRegistry`, and `WoodenChestAdapter` (`Blocks.CHEST` & `Blocks.TRAPPED_CHEST`, single & double chests)
- [x] 3.2 Register `MagicStorageAttachments.QUICK_STACK_ENABLED` (`AttachmentRegistry`, persistent `Codec.BOOL`, synced via `ByteBufCodecs.BOOL`) and implement `ChestOptInHelper` (with double-chest synchronization)
- [x] 3.3 Implement `OpenChestTracker` (`UseBlockCallback` + server tick sync) and server-side validation for `ToggleChestOptInPayload`

## 4. Terraria Quick Stack Engine & Networking
- [x] 4.1 Implement pure-logic `QuickStackEngine` (hotbar protection, exact item+component matching, `canPlaceItem`, partial-stack fill before empty slots, distance ordering)
- [x] 4.2 Implement `QuickStackService` (radius chunk scan, double-chest deduplication, blocked-chest skip, dirty marking, sound & result summary)
- [x] 4.3 Register `MagicStorageNetworking` payloads (`TriggerQuickStackPayload`, `ToggleChestOptInPayload`, `OpenChestSyncPayload`, `QuickStackResultPayload`) and wire `MagicStorageMod` entrypoint

## 5. Client UI — Inventory Button, Chest Toggle, Keybinds & Config Screen
- [x] 5.1 Add `AbstractContainerScreenAccessor` mixin (`leftPos`, `topPos`, `imageWidth`, `imageHeight`) and `MagicStorageKeybinds` (`G` Quick Stack, `K` Settings)
- [x] 5.2 Implement `InventoryScreenHandler` (Quick Stack button with Recipe Book shift tracking) and `ChestScreenHandler` (Magic Storage ON/OFF button synced via `OpenChestSyncPayload`)
- [x] 5.3 Implement native 26.3 `MagicStorageConfigScreen`, optional `MagicStorageModMenuApiImpl`, localization (`en_us.json`), and `MagicStorageClientMod` entrypoint

## 6. Nearby Opt-In Chest 3D Highlighting
- [x] 6.1 Implement `ChestHighlightRenderer` using Minecraft 26.3 `Gizmos.cuboid` + `GizmoStyle.strokeAndFill` with merged double-chest bounding boxes and live config toggle/color

## 7. Verification, CI, Docs & OpenSpec Archive
- [x] 7.1 Write and pass Layer 1 JUnit 5 unit tests (`./gradlew test`)
- [x] 7.2 Write and pass Layer 2 Headless Server GameTests (`./gradlew runGameTest` / `./gradlew build`)
- [x] 7.3 Write and pass Layer 3 Client GameTest (`./gradlew runClientGameTest`) and visually inspect all captured screenshots
- [x] 7.4 Add `.github/workflows/ci.yml`, `README.md`, `CHANGELOG.md`, mark all OpenSpec tasks done, and run `openspec archive quick-stack-v1`
