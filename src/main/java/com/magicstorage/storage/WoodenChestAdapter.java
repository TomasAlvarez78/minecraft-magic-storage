package com.magicstorage.storage;

import com.magicstorage.MagicStorageMod;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Adapter for vanilla Regular Chests ({@link Blocks#CHEST}) and Trapped Chests
 * ({@link Blocks#TRAPPED_CHEST}), handling both single and double chests.
 */
public final class WoodenChestAdapter extends AbstractChestAdapter {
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
}
