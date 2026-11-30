# Design: Magic Storage Quick Stack v1

## Architecture

Magic Storage is built for **Minecraft Java Edition 26.3 (Fabric)** using split environment source sets (`src/main` common/server, `src/client` client-only) and minimal-mixin hygiene.

### Key Architectural Decisions

1. **Extensible Container Adapter Registry (`StorageContainerAdapter` + `StorageContainerRegistry`)**
   - All world scanning, opt-in state synchronization, container resolution, UI screen matching, and highlight bounds calculation delegate to registered `StorageContainerAdapter` implementations.
   - v1 registers `WoodenChestAdapter` (`Blocks.CHEST` & `Blocks.TRAPPED_CHEST`, single + double chests).
   - Adding Copper Chests, Barrels, or Shulker Boxes in future OpenSpec changes requires adding one adapter class and one config toggle without modifying core Quick Stack, networking, or rendering logic.

2. **Per-Chest Opt-In via Fabric Data Attachments (`fabric-data-attachment-api-v1`)**
   - Registers `AttachmentType<Boolean>` (`magic_storage:quick_stack_enabled`) initialized to `false`, persisted with `Codec.BOOL`, and synced to clients with `ByteBufCodecs.BOOL` + `AttachmentSyncPredicate.all()`.
   - Eliminates custom NBT mixins and automatically keeps nearby clients aware of opted-in chests for 3D highlighting.
   - Double chests synchronize both halves via `ChestBlock.TYPE` and `ChestBlock.getConnectedDirection`.

3. **Open-Container Tracking & Server-Authoritative Validation**
   - Vanilla `ChestMenu` does not expose its world `BlockPos` to the client.
   - `OpenChestTracker` observes `UseBlockCallback` on the server, verifies when the player's active `containerMenu` matches the interacted container's adapter, and sends `OpenChestSyncPayload(containerId, canonicalPos, enabled)` to the client.
   - `ToggleChestOptInPayload(containerId, pos, enabled)` is validated server-side against the player's currently open menu ID, tracked `BlockPos`, interaction reach, and supported adapter before mutating state.

4. **Pure-Logic `QuickStackEngine` + Server `QuickStackService`**
   - `QuickStackEngine` operates on abstract slot containers so matching, partial-stack fill, empty-slot fill, hotbar exclusion, `canPlaceItem`, and distance-ordered container traversal are verified via fast JUnit 5 unit tests.
   - `QuickStackService` queries loaded chunks overlapping the player's radius box, deduplicates multi-block containers by canonical `BlockPos`, checks obstruction via `adapter.isBlocked(...)`, runs `QuickStackEngine`, marks modified block entities dirty, syncs player inventory, and sends `QuickStackResultPayload`.

5. **Client UI via `fabric-screen-api-v1` + Minimal Read-Only Accessor**
   - `InventoryScreenHandler` and `ChestScreenHandler` inject buttons via `ScreenEvents.AFTER_INIT` and `Screens.getButtons(screen)`.
   - Only a 4-method read-only `@Accessor` mixin (`AbstractContainerScreenAccessor`) is used to read protected `leftPos`, `topPos`, `imageWidth`, and `imageHeight` so buttons track Recipe Book open/close shifts cleanly.

6. **3D Chest Highlighting via Minecraft 26.3 `Gizmos`**
   - `ChestHighlightRenderer` hooks `LevelExtractionEvents.END_EXTRACTION` (or verified 26.3 Gizmo collector hook) and submits `Gizmos.cuboid(aabb, GizmoStyle.strokeAndFill(...))` for deduplicated opted-in containers within radius.
   - Uses each adapter's `getHighlightBounds(...)` (merging double-chest `VoxelShape` bounds into one seamless cuboid) with zero custom shaders or rendering mixins.

7. **Live Zero-Restart Configuration**
   - Persisted to `config/magic_storage.json` using bundled Gson (`defaults()`, `copy()`, `sanitize()`).
   - Shared across `MagicStorageConfigScreen` (native 26.3 `HeaderAndFooterLayout` + `GridLayout`), optional Mod Menu entrypoint (`clientCompileOnly`), `/magicstorage` commands, server engine, and client renderer.
