package com.magicstorage.storage;

import com.magicstorage.MagicStorageMod;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;

/**
 * Persistent, client-synchronized Fabric Data Attachments used by Magic Storage.
 */
public final class MagicStorageAttachments {
    public static final AttachmentType<Boolean> QUICK_STACK_ENABLED = AttachmentRegistry.create(
        Identifier.fromNamespaceAndPath(MagicStorageMod.MOD_ID, "quick_stack_enabled"),
        builder -> builder
            .initializer(() -> Boolean.FALSE)
            .persistent(Codec.BOOL)
            .syncWith(ByteBufCodecs.BOOL, AttachmentSyncPredicate.all())
    );

    private MagicStorageAttachments() {
    }

    public static void register() {
        // Forces static field initialization during mod startup.
    }
}
