package com.magicstorage.network;

import com.magicstorage.MagicStorageMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * C2S payload sent when the player clicks the Inventory Quick Stack button or presses the Quick Stack keybind.
 */
public record TriggerQuickStackPayload() implements CustomPacketPayload {
    public static final TriggerQuickStackPayload INSTANCE = new TriggerQuickStackPayload();
    public static final Type<TriggerQuickStackPayload> TYPE = new Type<>(
        Identifier.fromNamespaceAndPath(MagicStorageMod.MOD_ID, "trigger_quick_stack")
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, TriggerQuickStackPayload> CODEC =
        StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
