package com.magicstorage.storage;

import com.magicstorage.MagicStorageMod;
import com.magicstorage.config.MagicStorageConfig;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Adapter for all undyed and dyed Shulker Boxes, gated by {@link MagicStorageConfig#enableShulkerBoxes}.
 * Enforces vanilla directional lid-obstruction checks and forbids nesting shulker boxes.
 */
public final class ShulkerBoxAdapter implements StorageContainerAdapter {
    public static final ShulkerBoxAdapter INSTANCE = new ShulkerBoxAdapter();
    private static final Identifier ID = Identifier.fromNamespaceAndPath(MagicStorageMod.MOD_ID, "shulker_box");

    private ShulkerBoxAdapter() {
    }

    @Override
    public Identifier id() {
        return ID;
    }

    @Override
    public boolean isEnabledInConfig(MagicStorageConfig config) {
        return config.enableShulkerBoxes;
    }

    @Override
    public boolean matches(BlockState state, @Nullable BlockEntity blockEntity) {
        if (!(state.getBlock() instanceof ShulkerBoxBlock)) {
            return false;
        }
        return blockEntity == null || blockEntity instanceof ShulkerBoxBlockEntity;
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
        if (!(level.getBlockEntity(pos) instanceof ShulkerBoxBlockEntity shulkerBe)) {
            return true;
        }
        if (shulkerBe.getAnimationStatus() != ShulkerBoxBlockEntity.AnimationStatus.CLOSED) {
            return false;
        }
        if (!state.hasProperty(ShulkerBoxBlock.FACING)) {
            return false;
        }
        Direction facing = state.getValue(ShulkerBoxBlock.FACING);
        AABB lidDelta = Shulker.getProgressDeltaAabb(1.0F, facing, 0.0F, 0.5F, Vec3.atBottomCenterOf(pos)).deflate(1.0E-6);
        return !level.noCollision(lidDelta);
    }

    @Override
    public @Nullable Container resolveContainer(Level level, BlockPos pos, BlockState state) {
        return level.getBlockEntity(pos) instanceof ShulkerBoxBlockEntity shulkerBe ? shulkerBe : null;
    }

    @Override
    public boolean canAcceptItem(Container container, int slot, ItemStack stack) {
        if (!container.canPlaceItem(slot, stack)) {
            return false;
        }
        if (!stack.getItem().canFitInsideContainerItems()) {
            return false;
        }
        return !(Block.byItem(stack.getItem()) instanceof ShulkerBoxBlock);
    }

    @Override
    public AABB getHighlightBounds(Level level, BlockPos pos, BlockState state) {
        VoxelShape shape = state.getShape(level, pos);
        return shape.isEmpty() ? new AABB(pos) : shape.bounds().move(pos);
    }

    @Override
    public boolean matchesMenu(AbstractContainerMenu menu) {
        return menu instanceof ShulkerBoxMenu;
    }
}
