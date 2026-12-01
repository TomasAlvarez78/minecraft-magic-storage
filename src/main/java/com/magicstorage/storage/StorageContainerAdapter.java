package com.magicstorage.storage;

import com.magicstorage.config.MagicStorageConfig;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

/**
 * Pluggable adapter describing how Magic Storage discovers, synchronizes, opens,
 * checks obstruction for, validates item placement for, and highlights a family of storage containers.
 */
public interface StorageContainerAdapter {
    /**
     * Unique namespaced identifier for this adapter (e.g. {@code magic_storage:wooden_chest}).
     */
    Identifier id();

    /**
     * Returns true if this container family is currently enabled in configuration.
     */
    default boolean isEnabledInConfig(MagicStorageConfig config) {
        return true;
    }

    /**
     * Returns true if this adapter handles the given block state and block entity.
     */
    boolean matches(BlockState state, @Nullable BlockEntity blockEntity);

    /**
     * Returns all block positions belonging to this logical container (1 for single, 2 for double chest).
     */
    List<BlockPos> getAllPositions(Level level, BlockPos pos, BlockState state);

    /**
     * Returns a deterministic canonical block position representing this logical container
     * so multi-block containers are deduplicated cleanly.
     */
    BlockPos getCanonicalPos(Level level, BlockPos pos, BlockState state);

    /**
     * Returns true if this container is currently blocked from being opened (e.g., solid block on top of a chest
     * or obstructing a shulker box lid).
     */
    boolean isBlocked(Level level, BlockPos pos, BlockState state);

    /**
     * Resolves the unified {@link Container} inventory for this block (e.g., 54-slot CompoundContainer for double chests).
     */
    @Nullable
    Container resolveContainer(Level level, BlockPos pos, BlockState state);

    /**
     * Returns true if {@code stack} may legally be placed into {@code slot} of {@code container}.
     */
    default boolean canAcceptItem(Container container, int slot, ItemStack stack) {
        return container.canPlaceItem(slot, stack);
    }

    /**
     * Returns the world-space {@link AABB} enclosing this container for 3D highlighting.
     */
    AABB getHighlightBounds(Level level, BlockPos pos, BlockState state);

    /**
     * Returns true if the given open menu can represent this container type.
     */
    boolean matchesMenu(AbstractContainerMenu menu);
}
