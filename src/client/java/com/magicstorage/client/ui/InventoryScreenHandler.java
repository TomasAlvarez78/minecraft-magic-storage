package com.magicstorage.client.ui;

import com.magicstorage.client.MagicStorageKeybinds;
import com.magicstorage.config.MagicStorageConfigManager;
import com.magicstorage.mixin.client.AbstractContainerScreenAccessor;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;

/**
 * Injects the Terraria-style Quick Stack button into {@link InventoryScreen} and keeps
 * its position synced when the Recipe Book opens or closes.
 */
public final class InventoryScreenHandler {
    private static final int BUTTON_WIDTH = 82;
    private static final int BUTTON_HEIGHT = 18;
    private static final int MARGIN = 2;

    private InventoryScreenHandler() {
    }

    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!(screen instanceof InventoryScreen inventoryScreen)) {
                return;
            }
            AbstractContainerScreenAccessor bounds = (AbstractContainerScreenAccessor) inventoryScreen;
            int radius = MagicStorageConfigManager.get().radius;
            Component keyName = MagicStorageKeybinds.quickStackKey != null
                ? MagicStorageKeybinds.quickStackKey.getTranslatedKeyMessage()
                : Component.literal("G");

            Button quickStackButton = Button.builder(
                    Component.translatable("gui.magic_storage.quick_stack"),
                    btn -> MagicStorageKeybinds.triggerQuickStack()
                )
                .bounds(computeX(bounds), computeY(bounds), BUTTON_WIDTH, BUTTON_HEIGHT)
                .tooltip(Tooltip.create(Component.translatable(
                    "tooltip.magic_storage.quick_stack",
                    radius,
                    keyName
                )))
                .build();

            Screens.getWidgets(inventoryScreen).add(quickStackButton);

            ScreenEvents.afterTick(inventoryScreen).register(s -> {
                quickStackButton.setX(computeX(bounds));
                quickStackButton.setY(computeY(bounds));
            });
        });
    }

    private static int computeX(AbstractContainerScreenAccessor bounds) {
        int topY = bounds.magicStorage$getTopPos() - BUTTON_HEIGHT - MARGIN;
        if (topY >= 2) {
            return bounds.magicStorage$getLeftPos() + bounds.magicStorage$getImageWidth() - BUTTON_WIDTH;
        }
        return bounds.magicStorage$getLeftPos() + bounds.magicStorage$getImageWidth() + 4;
    }

    private static int computeY(AbstractContainerScreenAccessor bounds) {
        int topY = bounds.magicStorage$getTopPos() - BUTTON_HEIGHT - MARGIN;
        return topY >= 2 ? topY : bounds.magicStorage$getTopPos() + 4;
    }
}
