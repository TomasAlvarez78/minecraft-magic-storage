package com.magicstorage.mixin.client;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Minimal read-only accessor exposing container screen layout bounds so injected buttons
 * stay anchored accurately even when the Recipe Book shifts {@code leftPos}.
 */
@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {
    @Accessor("leftPos")
    int magicStorage$getLeftPos();

    @Accessor("topPos")
    int magicStorage$getTopPos();

    @Accessor("imageWidth")
    int magicStorage$getImageWidth();

    @Accessor("imageHeight")
    int magicStorage$getImageHeight();
}
