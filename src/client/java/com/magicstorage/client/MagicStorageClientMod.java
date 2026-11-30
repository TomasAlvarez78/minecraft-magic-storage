package com.magicstorage.client;

import com.magicstorage.client.render.ChestHighlightRenderer;
import com.magicstorage.client.ui.ChestScreenHandler;
import com.magicstorage.client.ui.ClientChestState;
import com.magicstorage.client.ui.InventoryScreenHandler;
import com.magicstorage.network.OpenChestSyncPayload;
import com.magicstorage.network.QuickStackResultPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/**
 * Client-only entrypoint for Magic Storage (UI hooks, keybinds, S2C receivers, and 3D highlighting).
 */
public final class MagicStorageClientMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(OpenChestSyncPayload.TYPE, (payload, context) ->
            context.client().execute(() -> ClientChestState.update(payload))
        );

        ClientPlayNetworking.registerGlobalReceiver(QuickStackResultPayload.TYPE, (payload, context) ->
            context.client().execute(() -> {
                if (context.client().player == null) {
                    return;
                }
                Component msg = payload.itemsMoved() > 0
                    ? Component.translatable(
                        "message.magic_storage.quick_stack.moved",
                        payload.itemsMoved(),
                        payload.containersTouched()
                    ).withStyle(ChatFormatting.GOLD)
                    : Component.translatable("message.magic_storage.quick_stack.none")
                        .withStyle(ChatFormatting.GRAY);
                context.client().player.sendOverlayMessage(msg);
            })
        );

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientChestState.clear());

        MagicStorageKeybinds.register();
        InventoryScreenHandler.register();
        ChestScreenHandler.register();
        ChestHighlightRenderer.register();
    }
}
