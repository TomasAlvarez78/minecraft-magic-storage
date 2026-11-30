package com.magicstorage.storage;

import com.magicstorage.network.OpenChestSyncPayload;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Tracks which supported storage container a {@link ServerPlayer} has currently opened
 * so the client UI can display and toggle its Magic Storage opt-in state safely.
 */
public final class OpenChestTracker {
    private static final double MAX_TOGGLE_DISTANCE_SQ = 100.0;
    private static final int PENDING_TIMEOUT_TICKS = 4;

    private static final Map<UUID, TrackedOpenContainer> TRACKED = new ConcurrentHashMap<>();

    private OpenChestTracker() {
    }

    public static void register() {
        UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
            if (level.isClientSide() || player.isSpectator() || !(player instanceof ServerPlayer serverPlayer)) {
                return InteractionResult.PASS;
            }
            if (serverPlayer.isSecondaryUseActive() && !serverPlayer.getItemInHand(hand).isEmpty()) {
                return InteractionResult.PASS;
            }
            BlockPos pos = hitResult.getBlockPos();
            Optional<StorageContainerAdapter> adapterOpt = StorageContainerRegistry.findAdapter(level, pos);
            if (adapterOpt.isPresent()) {
                StorageContainerAdapter adapter = adapterOpt.get();
                BlockState state = level.getBlockState(pos);
                BlockPos canonicalPos = adapter.getCanonicalPos(level, pos, state);
                TRACKED.put(
                    serverPlayer.getUUID(),
                    new TrackedOpenContainer(canonicalPos, adapter, level.dimension(), -1, PENDING_TIMEOUT_TICKS)
                );
            } else {
                TRACKED.remove(serverPlayer.getUUID());
            }
            return InteractionResult.PASS;
        });

        ServerTickEvents.END_SERVER_TICK.register(OpenChestTracker::onServerTick);
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> TRACKED.remove(handler.player.getUUID()));
    }

    private static void onServerTick(MinecraftServer server) {
        Iterator<Map.Entry<UUID, TrackedOpenContainer>> it = TRACKED.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, TrackedOpenContainer> entry = it.next();
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            if (player == null) {
                it.remove();
                continue;
            }
            TrackedOpenContainer tracked = entry.getValue();
            if (player.containerMenu == player.inventoryMenu) {
                if (tracked.syncedContainerId != -1) {
                    it.remove();
                } else {
                    tracked.pendingTicksRemaining--;
                    if (tracked.pendingTicksRemaining <= 0) {
                        it.remove();
                    }
                }
                continue;
            }
            if (tracked.adapter.matchesMenu(player.containerMenu)) {
                int containerId = player.containerMenu.containerId;
                if (tracked.syncedContainerId != containerId) {
                    tracked.syncedContainerId = containerId;
                    boolean optedIn = ChestOptInHelper.isOptedIn(player.level(), tracked.canonicalPos);
                    sendSync(player, containerId, tracked.canonicalPos, optedIn);
                }
            } else {
                it.remove();
            }
        }
    }

    /**
     * Handles a validated C2S request to toggle opt-in state for the player's currently open container.
     */
    public static boolean handleToggleRequest(ServerPlayer player, int containerId, BlockPos requestedPos, boolean enabled) {
        if (player.isSpectator()) {
            return false;
        }
        TrackedOpenContainer tracked = TRACKED.get(player.getUUID());
        if (tracked == null) {
            return false;
        }
        Level level = player.level();
        if (!tracked.dimension.equals(level.dimension())) {
            return false;
        }
        if (player.containerMenu == player.inventoryMenu
            || player.containerMenu.containerId != containerId
            || !tracked.adapter.matchesMenu(player.containerMenu)) {
            return false;
        }
        if (!tracked.canonicalPos.equals(requestedPos)) {
            return false;
        }
        if (player.blockPosition().distSqr(tracked.canonicalPos) > MAX_TOGGLE_DISTANCE_SQ) {
            return false;
        }
        Optional<StorageContainerAdapter> currentAdapter = StorageContainerRegistry.findAdapter(level, tracked.canonicalPos);
        if (currentAdapter.isEmpty() || !currentAdapter.get().matchesMenu(player.containerMenu)) {
            return false;
        }
        if (!ChestOptInHelper.setOptedIn(level, tracked.canonicalPos, enabled)) {
            return false;
        }
        boolean actual = ChestOptInHelper.isOptedIn(level, tracked.canonicalPos);
        sendSync(player, containerId, tracked.canonicalPos, actual);
        return true;
    }

    private static void sendSync(ServerPlayer player, int containerId, BlockPos canonicalPos, boolean optedIn) {
        if (ServerPlayNetworking.canSend(player, OpenChestSyncPayload.TYPE)) {
            ServerPlayNetworking.send(player, new OpenChestSyncPayload(containerId, canonicalPos, optedIn));
        }
    }

    private static final class TrackedOpenContainer {
        final BlockPos canonicalPos;
        final StorageContainerAdapter adapter;
        final ResourceKey<Level> dimension;
        int syncedContainerId;
        int pendingTicksRemaining;

        TrackedOpenContainer(
            BlockPos canonicalPos,
            StorageContainerAdapter adapter,
            ResourceKey<Level> dimension,
            int syncedContainerId,
            int pendingTicksRemaining
        ) {
            this.canonicalPos = canonicalPos;
            this.adapter = adapter;
            this.dimension = dimension;
            this.syncedContainerId = syncedContainerId;
            this.pendingTicksRemaining = pendingTicksRemaining;
        }
    }
}
