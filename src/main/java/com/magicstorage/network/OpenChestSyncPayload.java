package com.magicstorage.network;

import com.magicstorage.MagicStorageMod;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * S2C payload synchronizing the canonical position and Magic Storage opt-in state
 * of the supported storage container the player currently has open.
 */
public record OpenChestSyncPayload(int containerId, BlockPos pos, boolean enabled) implements CustomPacketPayload {
    public static final Type<OpenChestSyncPayload> TYPE = new Type<>(
        Identifier.fromNamespaceAndPath(MagicStorageMod.MOD_ID, "open_chest_sync")
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenChestSyncPayload> CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, OpenChestSyncPayload::containerId,
        BlockPos.STREAM_CODEC, OpenChestSyncPayload::pos,
        ByteBufCodecs.BOOL, OpenChestSyncPayload::enabled,
        OpenChestSyncPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
