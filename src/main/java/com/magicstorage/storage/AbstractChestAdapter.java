package com.magicstorage.storage;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Shared single/double chest implementation for {@link ChestBlock} subclasses
 * (wooden chests, trapped chests, and copper chests).
 */
abstract class AbstractChestAdapter implements StorageContainerAdapter {
    @Override
    public List<BlockPos> getAllPositions(Level level, BlockPos pos, BlockState state) {
        BlockPos immutable = pos.immutable();
        if (!state.hasProperty(ChestBlock.TYPE)) {
            return List.of(immutable);
        }
        ChestType type = state.getValue(ChestBlock.TYPE);
        if (type == ChestType.SINGLE) {
            return List.of(immutable);
        }
        Direction connectedDir = ChestBlock.getConnectedDirection(state);
        BlockPos otherPos = immutable.relative(connectedDir);
        BlockState otherState = level.getBlockState(otherPos);
        if (otherState.is(state.getBlock())
            && otherState.hasProperty(ChestBlock.TYPE)
            && otherState.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
            return immutable.compareTo(otherPos) <= 0
                ? List.of(immutable, otherPos)
                : List.of(otherPos, immutable);
        }
        return List.of(immutable);
    }

    @Override
    public BlockPos getCanonicalPos(Level level, BlockPos pos, BlockState state) {
        return getAllPositions(level, pos, state).getFirst();
    }

    @Override
    public boolean isBlocked(Level level, BlockPos pos, BlockState state) {
        for (BlockPos partPos : getAllPositions(level, pos, state)) {
            if (ChestBlock.isChestBlockedAt(level, partPos)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public @Nullable Container resolveContainer(Level level, BlockPos pos, BlockState state) {
        if (!(state.getBlock() instanceof ChestBlock chestBlock)) {
            return null;
        }
        return ChestBlock.getContainer(chestBlock, state, level, pos, false);
    }

    @Override
    public AABB getHighlightBounds(Level level, BlockPos pos, BlockState state) {
        List<BlockPos> positions = getAllPositions(level, pos, state);
        AABB combined = null;
        for (BlockPos partPos : positions) {
            BlockState partState = level.getBlockState(partPos);
            VoxelShape shape = partState.getShape(level, partPos);
            AABB partBounds = shape.isEmpty()
                ? new AABB(partPos)
                : shape.bounds().move(partPos);
            combined = combined == null ? partBounds : combined.minmax(partBounds);
        }
        return combined != null ? combined : new AABB(pos);
    }

    @Override
    public boolean matchesMenu(AbstractContainerMenu menu) {
        return menu instanceof ChestMenu;
    }
}
