package com.magicstorage.storage;

import com.magicstorage.MagicStorageMod;
import com.magicstorage.config.MagicStorageConfig;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.CopperChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Adapter for all unwaxed and waxed Copper Chest variants (single and double chests),
 * gated by {@link MagicStorageConfig#enableCopperChests}.
 */
public final class CopperChestAdapter extends AbstractChestAdapter {
    public static final CopperChestAdapter INSTANCE = new CopperChestAdapter();
    private static final Identifier ID = Identifier.fromNamespaceAndPath(MagicStorageMod.MOD_ID, "copper_chest");

    private CopperChestAdapter() {
    }

    @Override
    public Identifier id() {
        return ID;
    }

    @Override
    public boolean isEnabledInConfig(MagicStorageConfig config) {
        return config.enableCopperChests;
    }

    @Override
    public boolean matches(BlockState state, @Nullable BlockEntity blockEntity) {
        if (!(state.getBlock() instanceof CopperChestBlock)) {
            return false;
        }
        return blockEntity == null || blockEntity instanceof ChestBlockEntity;
    }
}
