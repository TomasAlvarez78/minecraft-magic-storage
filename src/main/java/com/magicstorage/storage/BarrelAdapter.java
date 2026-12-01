package com.magicstorage.storage;

import com.magicstorage.MagicStorageMod;
import com.magicstorage.config.MagicStorageConfig;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

/**
 * Adapter for vanilla Barrels ({@link Blocks#BARREL}), gated by {@link MagicStorageConfig#enableBarrels}.
 */
public final class BarrelAdapter implements StorageContainerAdapter {
    public static final BarrelAdapter INSTANCE = new BarrelAdapter();
    private static final Identifier ID = Identifier.fromNamespaceAndPath(MagicStorageMod.MOD_ID, "barrel");

    private BarrelAdapter() {
    }

    @Override
    public Identifier id() {
        return ID;
    }

    @Override
    public boolean isEnabledInConfig(MagicStorageConfig config) {
        return config.enableBarrels;
    }

    @Override
    public boolean matches(BlockState state, @Nullable BlockEntity blockEntity) {
        if (!state.is(Blocks.BARREL)) {
            return false;
        }
        return blockEntity == null || blockEntity instanceof BarrelBlockEntity;
    }

    @Override
    public List<BlockPos> getAllPositions(Level level, BlockPos pos, BlockState state) {
        return List.of(pos.immutable());
    }

    @Override
    public BlockPos getCanonicalPos(Level level, BlockPos pos, BlockState state) {
        return pos.immutable();
    }

    @Override
    public boolean isBlocked(Level level, BlockPos pos, BlockState state) {
        // Vanilla barrels can always open even when completely surrounded by solid blocks.
        return false;
    }

    @Override
    public @Nullable Container resolveContainer(Level level, BlockPos pos, BlockState state) {
        return level.getBlockEntity(pos) instanceof BarrelBlockEntity barrel ? barrel : null;
    }

    @Override
    public AABB getHighlightBounds(Level level, BlockPos pos, BlockState state) {
        return new AABB(pos);
    }

    @Override
    public boolean matchesMenu(AbstractContainerMenu menu) {
        return menu instanceof ChestMenu;
    }
}
