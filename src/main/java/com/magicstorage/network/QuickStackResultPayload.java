package com.magicstorage.network;

import com.magicstorage.MagicStorageMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * S2C payload reporting the result of a Quick Stack execution for action-bar feedback.
 */
public record QuickStackResultPayload(int itemsMoved, int containersTouched) implements CustomPacketPayload {
    public static final Type<QuickStackResultPayload> TYPE = new Type<>(
        Identifier.fromNamespaceAndPath(MagicStorageMod.MOD_ID, "quick_stack_result")
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, QuickStackResultPayload> CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, QuickStackResultPayload::itemsMoved,
        ByteBufCodecs.VAR_INT, QuickStackResultPayload::containersTouched,
        QuickStackResultPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
