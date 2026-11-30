package com.magicstorage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.magicstorage.logic.QuickStackEngine;
import com.magicstorage.logic.QuickStackEngine.SlotContainer;
import com.magicstorage.logic.QuickStackEngine.StackOps;
import com.magicstorage.logic.QuickStackEngine.Summary;
import com.magicstorage.logic.QuickStackEngine.TargetContainer;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import org.junit.jupiter.api.Test;

class QuickStackEngineTest {
    private record FakeStack(String item, String components, int count, int maxStack) {
        static final FakeStack EMPTY = new FakeStack("", "", 0, 64);

        static FakeStack of(String item, int count) {
            return new FakeStack(item, "", count, 64);
        }

        static FakeStack of(String item, String components, int count, int maxStack) {
            return new FakeStack(item, components, count, maxStack);
        }
    }

    private static final StackOps<FakeStack> OPS = new StackOps<>() {
        @Override
        public boolean isEmpty(FakeStack stack) {
            return stack == null || stack.count <= 0 || stack.item.isEmpty();
        }

        @Override
        public int getCount(FakeStack stack) {
            return stack.count;
        }

        @Override
        public int getMaxStackSize(FakeStack stack) {
            return stack.maxStack;
        }

        @Override
        public boolean isSameItemSameComponents(FakeStack a, FakeStack b) {
            return Objects.equals(a.item, b.item) && Objects.equals(a.components, b.components);
        }

        @Override
        public FakeStack copyWithCount(FakeStack stack, int count) {
            return new FakeStack(stack.item, stack.components, count, stack.maxStack);
        }

        @Override
        public FakeStack empty() {
            return FakeStack.EMPTY;
        }
    };

    private static final class ArrayContainer implements SlotContainer<FakeStack> {
        private final FakeStack[] slots;
        private final String disallowedItem;

        ArrayContainer(int size) {
            this(size, null);
        }

        ArrayContainer(int size, String disallowedItem) {
            this.slots = new FakeStack[size];
            Arrays.fill(this.slots, FakeStack.EMPTY);
            this.disallowedItem = disallowedItem;
        }

        @Override
        public int size() {
            return slots.length;
        }

        @Override
        public FakeStack get(int slot) {
            return slots[slot];
        }

        @Override
        public void set(int slot, FakeStack stack) {
            slots[slot] = stack;
        }

        @Override
        public boolean canPlace(int slot, FakeStack stack) {
            return disallowedItem == null || !disallowedItem.equals(stack.item);
        }
    }

    @Test
    void fillsPartialStacksBeforeEmptySlotsInMatchingChest() {
        ArrayContainer player = new ArrayContainer(36);
        player.set(9, FakeStack.of("cobblestone", 64));

        ArrayContainer chest = new ArrayContainer(27);
        chest.set(0, FakeStack.of("cobblestone", 50));

        Summary<String> summary = QuickStackEngine.quickStack(
            player,
            List.of(new TargetContainer<>("chest-a", 4.0, chest)),
            true,
            OPS
        );

        assertEquals(64, summary.itemsMoved());
        assertEquals(1, summary.containersTouched());
        assertTrue(OPS.isEmpty(player.get(9)));
        assertEquals(64, chest.get(0).count());
        assertEquals(50, chest.get(1).count());
        assertEquals("cobblestone", chest.get(1).item());
    }

    @Test
    void ignoresChestWithoutMatchingPrototypeItem() {
        ArrayContainer player = new ArrayContainer(36);
        player.set(9, FakeStack.of("diamond", 10));

        ArrayContainer emptyChest = new ArrayContainer(27);
        ArrayContainer dirtChest = new ArrayContainer(27);
        dirtChest.set(0, FakeStack.of("dirt", 16));

        Summary<String> summary = QuickStackEngine.quickStack(
            player,
            List.of(
                new TargetContainer<>("empty", 2.0, emptyChest),
                new TargetContainer<>("dirt", 3.0, dirtChest)
            ),
            true,
            OPS
        );

        assertEquals(0, summary.itemsMoved());
        assertEquals(0, summary.containersTouched());
        assertEquals(10, player.get(9).count());
    }

    @Test
    void respectsExactComponentsWhenMatching() {
        ArrayContainer player = new ArrayContainer(36);
        player.set(9, FakeStack.of("potion", "healing", 1, 1));
        player.set(10, FakeStack.of("potion", "swiftness", 1, 1));

        ArrayContainer chest = new ArrayContainer(27);
        chest.set(0, FakeStack.of("potion", "healing", 1, 1));

        Summary<String> summary = QuickStackEngine.quickStack(
            player,
            List.of(new TargetContainer<>("potions", 4.0, chest)),
            true,
            OPS
        );

        assertEquals(1, summary.itemsMoved());
        assertTrue(OPS.isEmpty(player.get(9)));
        assertEquals(1, player.get(10).count());
        assertEquals("healing", chest.get(1).components());
    }

    @Test
    void respectsHotbarExclusionAndAlwaysProtectsBeyondMainInventory() {
        ArrayContainer player = new ArrayContainer(41); // 0-8 hotbar, 9-35 main, 36-40 armor/offhand
        player.set(0, FakeStack.of("torch", 32));
        player.set(9, FakeStack.of("torch", 16));
        player.set(40, FakeStack.of("torch", 8));

        ArrayContainer chest = new ArrayContainer(27);
        chest.set(0, FakeStack.of("torch", 10));

        Summary<String> protectedSummary = QuickStackEngine.quickStack(
            player,
            List.of(new TargetContainer<>("c1", 5.0, chest)),
            true,
            OPS
        );
        assertEquals(16, protectedSummary.itemsMoved());
        assertEquals(32, player.get(0).count());
        assertTrue(OPS.isEmpty(player.get(9)));
        assertEquals(8, player.get(40).count());

        Summary<String> includeHotbarSummary = QuickStackEngine.quickStack(
            player,
            List.of(new TargetContainer<>("c1", 5.0, chest)),
            false,
            OPS
        );
        assertEquals(32, includeHotbarSummary.itemsMoved());
        assertTrue(OPS.isEmpty(player.get(0)));
        assertEquals(8, player.get(40).count()); // offhand still protected
        assertEquals(58, chest.get(0).count());
    }

    @Test
    void processesClosestMatchingChestFirstAndSpillsRemainderToFartherChest() {
        ArrayContainer player = new ArrayContainer(36);
        player.set(9, FakeStack.of("iron_ingot", 40));

        ArrayContainer closeFullAfterTen = new ArrayContainer(1);
        closeFullAfterTen.set(0, FakeStack.of("iron_ingot", 54));

        ArrayContainer farChest = new ArrayContainer(27);
        farChest.set(0, FakeStack.of("iron_ingot", 1));

        Summary<String> summary = QuickStackEngine.quickStack(
            player,
            List.of(
                new TargetContainer<>("far", 64.0, farChest),
                new TargetContainer<>("close", 4.0, closeFullAfterTen)
            ),
            true,
            OPS
        );

        assertEquals(40, summary.itemsMoved());
        assertEquals(List.of("close", "far"), summary.modifiedContainerIds());
        assertEquals(64, closeFullAfterTen.get(0).count());
        assertEquals(31, farChest.get(0).count());
        assertTrue(OPS.isEmpty(player.get(9)));
    }

    @Test
    void respectsContainerCanPlaceRule() {
        ArrayContainer player = new ArrayContainer(36);
        player.set(9, FakeStack.of("shulker_box", "", 1, 1));

        ArrayContainer restricted = new ArrayContainer(27, "shulker_box");
        restricted.set(0, FakeStack.of("shulker_box", "", 1, 1));

        Summary<String> summary = QuickStackEngine.quickStack(
            player,
            List.of(new TargetContainer<>("restricted", 2.0, restricted)),
            true,
            OPS
        );

        assertEquals(0, summary.itemsMoved());
        assertEquals(1, player.get(9).count());
    }
}
