package com.magicstorage.network;

import com.magicstorage.logic.QuickStackService;
import com.magicstorage.storage.OpenChestTracker;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

/**
 * Registers all C2S and S2C payload types and serverbound receivers for Magic Storage.
 */
public final class MagicStorageNetworking {
    private MagicStorageNetworking() {
    }

    public static void registerCommon() {
        PayloadTypeRegistry.serverboundPlay().register(TriggerQuickStackPayload.TYPE, TriggerQuickStackPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ToggleChestOptInPayload.TYPE, ToggleChestOptInPayload.CODEC);

        PayloadTypeRegistry.clientboundPlay().register(OpenChestSyncPayload.TYPE, OpenChestSyncPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(QuickStackResultPayload.TYPE, QuickStackResultPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(TriggerQuickStackPayload.TYPE, (payload, context) ->
            context.server().execute(() -> QuickStackService.execute(context.player()))
        );

        ServerPlayNetworking.registerGlobalReceiver(ToggleChestOptInPayload.TYPE, (payload, context) ->
            context.server().execute(() ->
                OpenChestTracker.handleToggleRequest(
                    context.player(),
                    payload.containerId(),
                    payload.pos(),
                    payload.enabled()
                )
            )
        );
    }
}
