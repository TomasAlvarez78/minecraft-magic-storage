package com.magicstorage.client;

import com.magicstorage.MagicStorageMod;
import com.magicstorage.client.ui.MagicStorageConfigScreen;
import com.magicstorage.network.TriggerQuickStackPayload;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

/**
 * Registers remappable client keybinds for Magic Storage.
 */
public final class MagicStorageKeybinds {
    public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
        Identifier.fromNamespaceAndPath(MagicStorageMod.MOD_ID, "main")
    );

    public static KeyMapping quickStackKey;
    public static KeyMapping openConfigKey;

    private MagicStorageKeybinds() {
    }

    public static void register() {
        quickStackKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.magic_storage.quick_stack",
            InputConstants.KEY_G,
            CATEGORY
        ));

        openConfigKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.magic_storage.open_config",
            InputConstants.KEY_K,
            CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(MagicStorageKeybinds::onClientTick);
    }

    private static void onClientTick(Minecraft client) {
        if (client.player == null) {
            return;
        }
        while (quickStackKey.consumeClick()) {
            triggerQuickStack();
        }
        while (openConfigKey.consumeClick()) {
            if (client.gui.screen() == null) {
                client.gui.setScreen(new MagicStorageConfigScreen(null));
            }
        }
    }

    public static void triggerQuickStack() {
        if (ClientPlayNetworking.canSend(TriggerQuickStackPayload.TYPE)) {
            ClientPlayNetworking.send(TriggerQuickStackPayload.INSTANCE);
        }
    }
}
