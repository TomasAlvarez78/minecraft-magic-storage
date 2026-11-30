package com.magicstorage.logic;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Pure-logic Terraria-style Quick Stack engine.
 *
 * <p>Decoupled from Minecraft bootstrap registries via {@link StackOps} and {@link SlotContainer}
 * so all stacking, matching, hotbar-exclusion, and distance-ordering rules can be unit tested directly.
 */
public final class QuickStackEngine {
    public static final int HOTBAR_SIZE = 9;
    public static final int MAIN_INVENTORY_SIZE = 36;

    private QuickStackEngine() {
    }

    public interface StackOps<S> {
        boolean isEmpty(S stack);

        int getCount(S stack);

        int getMaxStackSize(S stack);

        boolean isSameItemSameComponents(S a, S b);

        S copyWithCount(S stack, int count);

        S empty();
    }

    public interface SlotContainer<S> {
        int size();

        S get(int slot);

        void set(int slot, S stack);

        default boolean canPlace(int slot, S stack) {
            return true;
        }
    }

    public record TargetContainer<S, ID extends Comparable<? super ID>>(
        ID id,
        double distanceSq,
        SlotContainer<S> container
    ) {
        public TargetContainer {
            Objects.requireNonNull(id, "id");
            Objects.requireNonNull(container, "container");
        }
    }

    public record Summary<ID>(int itemsMoved, int stacksMoved, List<ID> modifiedContainerIds) {
        public int containersTouched() {
            return modifiedContainerIds.size();
        }
    }

    /**
     * Executes Terraria-style Quick Stack from {@code playerInventory} into {@code targets}.
     *
     * <ul>
     *   <li>Processes targets ordered by ascending {@code distanceSq}, breaking ties by {@code id}.</li>
     *   <li>Skips slots {@code 0..8} when {@code excludeHotbar} is true, and never touches slots {@code >= 36} (armor/offhand).</li>
     *   <li>Only transfers a player stack into a container that already holds at least one matching stack.</li>
     *   <li>Fills existing partial matching stacks first, then moves remaining items into empty slots in that container.</li>
     * </ul>
     */
    public static <S, ID extends Comparable<? super ID>> Summary<ID> quickStack(
        SlotContainer<S> playerInventory,
        List<TargetContainer<S, ID>> targets,
        boolean excludeHotbar,
        StackOps<S> ops
    ) {
        Objects.requireNonNull(playerInventory, "playerInventory");
        Objects.requireNonNull(targets, "targets");
        Objects.requireNonNull(ops, "ops");

        int startSlot = excludeHotbar ? HOTBAR_SIZE : 0;
        int endSlot = Math.min(playerInventory.size(), MAIN_INVENTORY_SIZE);
        if (startSlot >= endSlot || targets.isEmpty()) {
            return new Summary<>(0, 0, List.of());
        }

        List<TargetContainer<S, ID>> ordered = new ArrayList<>(targets);
        ordered.sort(Comparator
            .<TargetContainer<S, ID>>comparingDouble(TargetContainer::distanceSq)
            .thenComparing(TargetContainer::id));

        int totalItemsMoved = 0;
        int totalStacksMoved = 0;
        List<ID> modifiedIds = new ArrayList<>();

        for (TargetContainer<S, ID> target : ordered) {
            SlotContainer<S> chest = target.container();
            List<S> prototypes = collectPrototypes(chest, ops);
            if (prototypes.isEmpty()) {
                continue;
            }

            boolean chestModified = false;

            for (int playerSlot = startSlot; playerSlot < endSlot; playerSlot++) {
                S source = playerInventory.get(playerSlot);
                if (ops.isEmpty(source) || !containsMatchingPrototype(prototypes, source, ops)) {
                    continue;
                }

                int remaining = ops.getCount(source);
                int movedFromThisSlot = 0;

                // Pass 1: Top off existing partial stacks of the exact same item + components.
                for (int chestSlot = 0; chestSlot < chest.size() && remaining > 0; chestSlot++) {
                    S existing = chest.get(chestSlot);
                    if (ops.isEmpty(existing) || !ops.isSameItemSameComponents(source, existing)) {
                        continue;
                    }
                    int maxStack = ops.getMaxStackSize(existing);
                    int existingCount = ops.getCount(existing);
                    if (existingCount >= maxStack || !chest.canPlace(chestSlot, source)) {
                        continue;
                    }
                    int transfer = Math.min(remaining, maxStack - existingCount);
                    chest.set(chestSlot, ops.copyWithCount(existing, existingCount + transfer));
                    remaining -= transfer;
                    movedFromThisSlot += transfer;
                }

                // Pass 2: Move any remaining items of this matching stack into empty slots in the same chest.
                for (int chestSlot = 0; chestSlot < chest.size() && remaining > 0; chestSlot++) {
                    S existing = chest.get(chestSlot);
                    if (!ops.isEmpty(existing) || !chest.canPlace(chestSlot, source)) {
                        continue;
                    }
                    int maxStack = ops.getMaxStackSize(source);
                    int transfer = Math.min(remaining, maxStack);
                    chest.set(chestSlot, ops.copyWithCount(source, transfer));
                    remaining -= transfer;
                    movedFromThisSlot += transfer;
                }

                if (movedFromThisSlot > 0) {
                    if (remaining <= 0) {
                        playerInventory.set(playerSlot, ops.empty());
                    } else {
                        playerInventory.set(playerSlot, ops.copyWithCount(source, remaining));
                    }
                    totalItemsMoved += movedFromThisSlot;
                    totalStacksMoved++;
                    chestModified = true;
                }
            }

            if (chestModified) {
                modifiedIds.add(target.id());
            }
        }

        return new Summary<>(totalItemsMoved, totalStacksMoved, List.copyOf(modifiedIds));
    }

    private static <S> List<S> collectPrototypes(SlotContainer<S> container, StackOps<S> ops) {
        List<S> prototypes = new ArrayList<>();
        for (int i = 0; i < container.size(); i++) {
            S stack = container.get(i);
            if (ops.isEmpty(stack)) {
                continue;
            }
            if (!containsMatchingPrototype(prototypes, stack, ops)) {
                prototypes.add(stack);
            }
        }
        return prototypes;
    }

    private static <S> boolean containsMatchingPrototype(List<S> prototypes, S candidate, StackOps<S> ops) {
        for (S proto : prototypes) {
            if (ops.isSameItemSameComponents(proto, candidate)) {
                return true;
            }
        }
        return false;
    }
}
