package com.magicstorage.storage;

import com.magicstorage.MagicStorageMod;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * v1 adapter for vanilla Regular Chests ({@link Blocks#CHEST}) and Trapped Chests
 * ({@link Blocks#TRAPPED_CHEST}), handling both single and double chests.
 */
public final class WoodenChestAdapter implements StorageContainerAdapter {
    public static final WoodenChestAdapter INSTANCE = new WoodenChestAdapter();
    private static final Identifier ID = Identifier.fromNamespaceAndPath(MagicStorageMod.MOD_ID, "wooden_chest");

    private WoodenChestAdapter() {
    }

    @Override
    public Identifier id() {
        return ID;
    }

    @Override
    public boolean matches(BlockState state, @Nullable BlockEntity blockEntity) {
        boolean isWoodenChest = state.is(Blocks.CHEST) || state.is(Blocks.TRAPPED_CHEST);
        if (!isWoodenChest) {
            return false;
        }
        return blockEntity == null || blockEntity instanceof ChestBlockEntity;
    }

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
