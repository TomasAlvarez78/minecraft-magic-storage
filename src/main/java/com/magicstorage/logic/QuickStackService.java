package com.magicstorage.logic;

import com.magicstorage.config.MagicStorageConfig;
import com.magicstorage.config.MagicStorageConfigManager;
import com.magicstorage.network.QuickStackResultPayload;
import com.magicstorage.storage.ChestOptInHelper;
import com.magicstorage.storage.StorageContainerAdapter;
import com.magicstorage.storage.StorageContainerRegistry;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Server-authoritative orchestrator that discovers nearby opted-in containers,
 * executes {@link QuickStackEngine}, marks modified block entities dirty, and notifies the player.
 */
public final class QuickStackService {
    private static final QuickStackEngine.StackOps<ItemStack> ITEM_STACK_OPS = new QuickStackEngine.StackOps<>() {
        @Override
        public boolean isEmpty(ItemStack stack) {
            return stack == null || stack.isEmpty();
        }

        @Override
        public int getCount(ItemStack stack) {
            return stack.getCount();
        }

        @Override
        public int getMaxStackSize(ItemStack stack) {
            return stack.getMaxStackSize();
        }

        @Override
        public boolean isSameItemSameComponents(ItemStack a, ItemStack b) {
            return ItemStack.isSameItemSameComponents(a, b);
        }

        @Override
        public ItemStack copyWithCount(ItemStack stack, int count) {
            return stack.copyWithCount(count);
        }

        @Override
        public ItemStack empty() {
            return ItemStack.EMPTY;
        }
    };

    private QuickStackService() {
    }

    public record Result(int itemsMoved, int stacksMoved, int containersTouched) {
    }

    public static Result execute(ServerPlayer player) {
        if (player.isSpectator()) {
            return new Result(0, 0, 0);
        }

        MagicStorageConfig config = MagicStorageConfigManager.get();
        ServerLevel level = player.level();
        Vec3 playerRef = MagicStorageMath.getPlayerReferencePoint(player);
        int radius = config.radius;

        int minChunkX = SectionPos.blockToSectionCoord((int) Math.floor(playerRef.x - radius));
        int maxChunkX = SectionPos.blockToSectionCoord((int) Math.floor(playerRef.x + radius));
        int minChunkZ = SectionPos.blockToSectionCoord((int) Math.floor(playerRef.z - radius));
        int maxChunkZ = SectionPos.blockToSectionCoord((int) Math.floor(playerRef.z + radius));

        Set<BlockPos> seenCanonical = new HashSet<>();
        List<QuickStackEngine.TargetContainer<ItemStack, BlockPos>> targets = new ArrayList<>();
        Map<BlockPos, List<BlockPos>> containerBlockPositions = new HashMap<>();

        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) {
                    continue;
                }
                for (Map.Entry<BlockPos, BlockEntity> entry : chunk.getBlockEntities().entrySet()) {
                    BlockPos pos = entry.getKey();
                    BlockEntity blockEntity = entry.getValue();
                    BlockState state = blockEntity.getBlockState();

                    Optional<StorageContainerAdapter> adapterOpt = StorageContainerRegistry.findAdapter(state, blockEntity);
                    if (adapterOpt.isEmpty()) {
                        continue;
                    }
                    StorageContainerAdapter adapter = adapterOpt.get();
                    BlockPos canonicalPos = adapter.getCanonicalPos(level, pos, state);
                    if (!seenCanonical.add(canonicalPos)) {
                        continue;
                    }
                    if (!ChestOptInHelper.isOptedIn(level, canonicalPos, level.getBlockState(canonicalPos), adapter)) {
                        continue;
                    }
                    BlockState canonicalState = level.getBlockState(canonicalPos);
                    AABB bounds = adapter.getHighlightBounds(level, canonicalPos, canonicalState);
                    if (!MagicStorageMath.isWithinRadius(playerRef, bounds, radius)) {
                        continue;
                    }
                    if (adapter.isBlocked(level, canonicalPos, canonicalState)) {
                        continue;
                    }
                    Container resolved = adapter.resolveContainer(level, canonicalPos, canonicalState);
                    if (resolved == null) {
                        continue;
                    }

                    double distSq = MagicStorageMath.distanceSqToBounds(playerRef, bounds);
                    targets.add(new QuickStackEngine.TargetContainer<>(canonicalPos, distSq, wrapContainer(resolved, adapter)));
                    containerBlockPositions.put(canonicalPos, adapter.getAllPositions(level, canonicalPos, canonicalState));
                }
            }
        }

        Inventory inventory = player.getInventory();
        QuickStackEngine.Summary<BlockPos> summary = QuickStackEngine.quickStack(
            wrapInventory(inventory),
            targets,
            config.excludeHotbar,
            ITEM_STACK_OPS
        );

        if (summary.itemsMoved() > 0) {
            for (BlockPos modifiedCanonical : summary.modifiedContainerIds()) {
                List<BlockPos> allParts = containerBlockPositions.getOrDefault(modifiedCanonical, List.of(modifiedCanonical));
                for (BlockPos partPos : allParts) {
                    BlockEntity be = level.getBlockEntity(partPos);
                    if (be != null) {
                        be.setChanged();
                    }
                }
            }
            inventory.setChanged();
            player.inventoryMenu.broadcastChanges();
            if (player.containerMenu != player.inventoryMenu) {
                player.containerMenu.broadcastChanges();
            }

            if (config.playFeedbackSound) {
                level.playSound(
                    null,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    SoundEvents.ITEM_PICKUP,
                    SoundSource.PLAYERS,
                    0.45f,
                    1.25f
                );
            }
        }

        if (ServerPlayNetworking.canSend(player, QuickStackResultPayload.TYPE)) {
            ServerPlayNetworking.send(player, new QuickStackResultPayload(summary.itemsMoved(), summary.containersTouched()));
        }

        return new Result(summary.itemsMoved(), summary.stacksMoved(), summary.containersTouched());
    }

    private static QuickStackEngine.SlotContainer<ItemStack> wrapInventory(Inventory inventory) {
        return new QuickStackEngine.SlotContainer<>() {
            @Override
            public int size() {
                return QuickStackEngine.MAIN_INVENTORY_SIZE;
            }

            @Override
            public ItemStack get(int slot) {
                return inventory.getItem(slot);
            }

            @Override
            public void set(int slot, ItemStack stack) {
                inventory.setItem(slot, stack);
            }
        };
    }

    private static QuickStackEngine.SlotContainer<ItemStack> wrapContainer(Container container, StorageContainerAdapter adapter) {
        return new QuickStackEngine.SlotContainer<>() {
            @Override
            public int size() {
                return container.getContainerSize();
            }

            @Override
            public ItemStack get(int slot) {
                return container.getItem(slot);
            }

            @Override
            public void set(int slot, ItemStack stack) {
                container.setItem(slot, stack);
            }

            @Override
            public boolean canPlace(int slot, ItemStack stack) {
                return adapter.canAcceptItem(container, slot, stack);
            }
        };
    }
}
