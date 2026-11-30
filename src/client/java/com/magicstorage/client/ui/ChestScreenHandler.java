package com.magicstorage.client.ui;

import com.magicstorage.mixin.client.AbstractContainerScreenAccessor;
import com.magicstorage.network.OpenChestSyncPayload;
import com.magicstorage.network.ToggleChestOptInPayload;
import com.magicstorage.storage.StorageContainerRegistry;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

/**
 * Injects the Magic Storage opt-in ON/OFF toggle button into supported container screens.
 */
public final class ChestScreenHandler {
    private static final int BUTTON_WIDTH = 124;
    private static final int BUTTON_HEIGHT = 18;
    private static final int MARGIN = 2;

    private ChestScreenHandler() {
    }

    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!(screen instanceof AbstractContainerScreen<?> containerScreen)) {
                return;
            }
            AbstractContainerMenu menu = containerScreen.getMenu();
            if (!StorageContainerRegistry.supportsMenu(menu)) {
                return;
            }

            AbstractContainerScreenAccessor bounds = (AbstractContainerScreenAccessor) containerScreen;
            int containerId = menu.containerId;

            Button toggleButton = Button.builder(
                    buildLabel(false),
                    btn -> {
                        OpenChestSyncPayload synced = ClientChestState.getForContainer(containerId);
                        if (synced != null && ClientPlayNetworking.canSend(ToggleChestOptInPayload.TYPE)) {
                            ClientPlayNetworking.send(
                                new ToggleChestOptInPayload(containerId, synced.pos(), !synced.enabled())
                            );
                        }
                    }
                )
                .bounds(computeX(bounds), computeY(bounds), BUTTON_WIDTH, BUTTON_HEIGHT)
                .build();

            refreshButton(toggleButton, containerId);
            Screens.getWidgets(containerScreen).add(toggleButton);

            ScreenEvents.afterTick(containerScreen).register(s -> {
                toggleButton.setX(computeX(bounds));
                toggleButton.setY(computeY(bounds));
                refreshButton(toggleButton, containerId);
            });

            ScreenEvents.remove(containerScreen).register(s -> {
                if (ClientChestState.getForContainer(containerId) != null) {
                    ClientChestState.clear();
                }
            });
        });
    }

    private static void refreshButton(Button button, int containerId) {
        OpenChestSyncPayload synced = ClientChestState.getForContainer(containerId);
        if (synced == null) {
            button.visible = false;
            button.active = false;
            return;
        }
        button.visible = true;
        button.active = true;
        button.setMessage(buildLabel(synced.enabled()));
        button.setTooltip(Tooltip.create(Component.translatable(
            synced.enabled()
                ? "tooltip.magic_storage.chest_toggle.on"
                : "tooltip.magic_storage.chest_toggle.off"
        )));
    }

    private static Component buildLabel(boolean enabled) {
        return Component.translatable(
            enabled ? "gui.magic_storage.chest_toggle.on" : "gui.magic_storage.chest_toggle.off"
        ).withStyle(enabled ? ChatFormatting.GOLD : ChatFormatting.GRAY);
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
