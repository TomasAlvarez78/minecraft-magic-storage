package com.magicstorage.client.ui;

import com.magicstorage.network.OpenChestSyncPayload;
import net.minecraft.core.BlockPos;
import org.jetbrains.annotations.Nullable;

/**
 * Holds client-side synchronized metadata for the currently open supported storage container.
 */
public final class ClientChestState {
    private static volatile @Nullable OpenChestSyncPayload current;

    private ClientChestState() {
    }

    public static void update(OpenChestSyncPayload payload) {
        current = payload;
    }

    public static void clear() {
        current = null;
    }

    public static @Nullable OpenChestSyncPayload getForContainer(int containerId) {
        OpenChestSyncPayload state = current;
        if (state != null && state.containerId() == containerId) {
            return state;
        }
        return null;
    }

    public static @Nullable BlockPos getOpenPos(int containerId) {
        OpenChestSyncPayload state = getForContainer(containerId);
        return state != null ? state.pos() : null;
    }
}
