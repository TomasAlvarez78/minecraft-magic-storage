package com.magicstorage;

import com.magicstorage.command.MagicStorageCommands;
import com.magicstorage.config.MagicStorageConfigManager;
import com.magicstorage.network.MagicStorageNetworking;
import com.magicstorage.storage.MagicStorageAttachments;
import com.magicstorage.storage.OpenChestTracker;
import com.magicstorage.storage.StorageContainerRegistry;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Common/server entrypoint for Magic Storage.
 */
public final class MagicStorageMod implements ModInitializer {
    public static final String MOD_ID = "magic_storage";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        MagicStorageConfigManager.load();
        StorageContainerRegistry.registerDefaults();
        MagicStorageAttachments.register();
        MagicStorageNetworking.registerCommon();
        OpenChestTracker.register();
        MagicStorageCommands.register();

        LOGGER.info("Magic Storage initialized (radius={} blocks, excludeHotbar={})",
            MagicStorageConfigManager.get().radius,
            MagicStorageConfigManager.get().excludeHotbar);
    }
}
