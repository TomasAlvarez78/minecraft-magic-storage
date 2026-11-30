package com.magicstorage.storage;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Reads and updates the persistent Magic Storage opt-in flag across single or multi-block containers.
 */
public final class ChestOptInHelper {
    private ChestOptInHelper() {
    }

    public static boolean isSupportedContainer(Level level, BlockPos pos) {
        return StorageContainerRegistry.findAdapter(level, pos).isPresent();
    }

    public static boolean isOptedIn(Level level, BlockPos pos) {
        Optional<StorageContainerAdapter> adapterOpt = StorageContainerRegistry.findAdapter(level, pos);
        if (adapterOpt.isEmpty()) {
            return false;
        }
        return isOptedIn(level, pos, level.getBlockState(pos), adapterOpt.get());
    }

    public static boolean isOptedIn(Level level, BlockPos pos, BlockState state, StorageContainerAdapter adapter) {
        List<BlockPos> positions = adapter.getAllPositions(level, pos, state);
        for (BlockPos partPos : positions) {
            BlockEntity be = level.getBlockEntity(partPos);
            if (be != null && Boolean.TRUE.equals(be.getAttachedOrElse(MagicStorageAttachments.QUICK_STACK_ENABLED, Boolean.FALSE))) {
                return true;
            }
        }
        return false;
    }

    /**
     * Updates the opt-in flag on all halves of the logical container and marks them dirty for persistence.
     *
     * @return true if the block was a supported container and its state was updated
     */
    public static boolean setOptedIn(Level level, BlockPos pos, boolean enabled) {
        Optional<StorageContainerAdapter> adapterOpt = StorageContainerRegistry.findAdapter(level, pos);
        if (adapterOpt.isEmpty()) {
            return false;
        }
        StorageContainerAdapter adapter = adapterOpt.get();
        BlockState state = level.getBlockState(pos);
        List<BlockPos> positions = adapter.getAllPositions(level, pos, state);
        boolean updatedAny = false;
        for (BlockPos partPos : positions) {
            BlockEntity be = level.getBlockEntity(partPos);
            if (be != null) {
                be.setAttached(MagicStorageAttachments.QUICK_STACK_ENABLED, enabled);
                be.setChanged();
                updatedAny = true;
            }
        }
        return updatedAny;
    }
}
