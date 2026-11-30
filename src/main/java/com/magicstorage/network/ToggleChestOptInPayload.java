package com.magicstorage.network;

import com.magicstorage.MagicStorageMod;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * C2S payload requesting to toggle Magic Storage opt-in for the player's currently open container.
 */
public record ToggleChestOptInPayload(int containerId, BlockPos pos, boolean enabled) implements CustomPacketPayload {
    public static final Type<ToggleChestOptInPayload> TYPE = new Type<>(
        Identifier.fromNamespaceAndPath(MagicStorageMod.MOD_ID, "toggle_chest_opt_in")
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, ToggleChestOptInPayload> CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, ToggleChestOptInPayload::containerId,
        BlockPos.STREAM_CODEC, ToggleChestOptInPayload::pos,
        ByteBufCodecs.BOOL, ToggleChestOptInPayload::enabled,
        ToggleChestOptInPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
