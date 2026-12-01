package com.magicstorage.storage;

import com.magicstorage.config.MagicStorageConfig;
import com.magicstorage.config.MagicStorageConfigManager;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Central registry of {@link StorageContainerAdapter} instances supported by Magic Storage.
 */
public final class StorageContainerRegistry {
    private static final CopyOnWriteArrayList<StorageContainerAdapter> ADAPTERS = new CopyOnWriteArrayList<>();
    private static volatile boolean defaultsRegistered = false;

    private StorageContainerRegistry() {
    }

    public static synchronized void registerDefaults() {
        if (defaultsRegistered) {
            return;
        }
        register(WoodenChestAdapter.INSTANCE);
        register(CopperChestAdapter.INSTANCE);
        register(BarrelAdapter.INSTANCE);
        register(ShulkerBoxAdapter.INSTANCE);
        defaultsRegistered = true;
    }

    public static void register(StorageContainerAdapter adapter) {
        Objects.requireNonNull(adapter, "adapter");
        ADAPTERS.removeIf(existing -> existing.id().equals(adapter.id()));
        ADAPTERS.add(adapter);
    }

    public static List<StorageContainerAdapter> all() {
        return Collections.unmodifiableList(ADAPTERS);
    }

    public static Optional<StorageContainerAdapter> findAdapter(BlockState state, @Nullable BlockEntity blockEntity) {
        if (state == null) {
            return Optional.empty();
        }
        MagicStorageConfig config = MagicStorageConfigManager.get();
        for (StorageContainerAdapter adapter : ADAPTERS) {
            if (adapter.isEnabledInConfig(config) && adapter.matches(state, blockEntity)) {
                return Optional.of(adapter);
            }
        }
        return Optional.empty();
    }

    public static Optional<StorageContainerAdapter> findAdapter(Level level, BlockPos pos) {
        if (level == null || pos == null) {
            return Optional.empty();
        }
        BlockState state = level.getBlockState(pos);
        BlockEntity be = level.getBlockEntity(pos);
        return findAdapter(state, be);
    }

    public static boolean supportsMenu(AbstractContainerMenu menu) {
        if (menu == null) {
            return false;
        }
        MagicStorageConfig config = MagicStorageConfigManager.get();
        for (StorageContainerAdapter adapter : ADAPTERS) {
            if (adapter.isEnabledInConfig(config) && adapter.matchesMenu(menu)) {
                return true;
            }
        }
        return false;
    }
}
