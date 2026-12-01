# Design: Extra Containers (`v0.2.0`)

## Architectural Changes

1. **Config-Gated Adapter Registry (`StorageContainerAdapter` + `StorageContainerRegistry`)**
   - Add `default boolean isEnabledInConfig(MagicStorageConfig config)` and `default boolean canAcceptItem(Container container, int slot, ItemStack stack)` to `StorageContainerAdapter`.
   - Gate `StorageContainerRegistry.findAdapter(...)` and `StorageContainerRegistry.supportsMenu(...)` by `adapter.isEnabledInConfig(MagicStorageConfigManager.get())`.
   - Because `OpenChestTracker`, `QuickStackService`, `ChestHighlightRenderer`, and `ChestScreenHandler` all resolve containers through `StorageContainerRegistry`, toggling any container type ON/OFF takes effect live across the entire mod without touching per-block saved attachments.

2. **Shared Chest Base (`AbstractChestAdapter`)**
   - Extract double-chest traversal, canonicalization, obstruction check (`ChestBlock.isChestBlockedAt`), `ChestBlock.getContainer`, and merged `VoxelShape` highlight bounds into package-private `AbstractChestAdapter`.
   - `WoodenChestAdapter` (`Blocks.CHEST` / `Blocks.TRAPPED_CHEST`, always enabled) and `CopperChestAdapter` (`CopperChestBlock`, gated by `enableCopperChests`) both extend `AbstractChestAdapter`.

3. **Barrel Adapter (`BarrelAdapter`)**
   - Matches `Blocks.BARREL` / `BarrelBlockEntity`, single position, `isBlocked(...) == false`, `resolveContainer(...)` returns the `BarrelBlockEntity`, highlight bounds `new AABB(pos)`, `matchesMenu(menu)` matches `ChestMenu`, gated by `enableBarrels`.

4. **Shulker Box Adapter (`ShulkerBoxAdapter`)**
   - Matches `ShulkerBoxBlock` / `ShulkerBoxBlockEntity`, single position, `matchesMenu(menu)` matches `ShulkerBoxMenu`, gated by `enableShulkerBoxes`.
   - `isBlocked(...)` mirrors vanilla `ShulkerBoxBlock.canOpen(...)` via `Shulker.getProgressDeltaAabb(1.0F, facing, 0.0F, 0.5F, Vec3.atBottomCenterOf(pos)).deflate(1.0E-6)` and `level.noCollision(...)`.
   - `canAcceptItem(...)` checks `container.canPlaceItem(slot, stack) && stack.getItem().canFitInsideContainerItems() && !(Block.byItem(stack.getItem()) instanceof ShulkerBoxBlock)` to strictly forbid nesting shulkers.

5. **Compact 2-Column Native Settings Screen (`MagicStorageConfigScreen`)**
   - Arrange all 8 settings into 4 clean rows of 2 columns (2 validated `EditBox` pairs on Row 1 + 6 `CycleButton.onOffBuilder` toggles across Rows 2–4) so the screen fits comfortably inside `854×480` with zero overlap or scrolling.
