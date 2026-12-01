package com.magicstorage.gametest;

import com.magicstorage.config.MagicStorageConfig;
import com.magicstorage.config.MagicStorageConfigManager;
import com.magicstorage.logic.QuickStackService;
import com.magicstorage.storage.ChestOptInHelper;
import com.magicstorage.storage.StorageContainerRegistry;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.state.properties.ChestType;

/**
 * Headless Minecraft 26.3 Server GameTests for Magic Storage.
 */
@SuppressWarnings("removal")
public final class MagicStorageGameTests {

    @GameTest(maxTicks = 40)
    public void chestDefaultsToOptOut(GameTestHelper helper) {
        MagicStorageConfig backup = MagicStorageConfigManager.get().copy();
        try {
            MagicStorageConfigManager.setInMemory(MagicStorageConfig.defaults());
            BlockPos relChest = new BlockPos(1, 1, 1);
            helper.setBlock(relChest, Blocks.CHEST);

            BlockPos absChest = helper.absolutePos(relChest);
            ServerLevel level = helper.getLevel();
            helper.assertFalse(ChestOptInHelper.isOptedIn(level, absChest), Component.literal("New chest must default to opt-out"));

            ChestBlockEntity chestBe = (ChestBlockEntity) level.getBlockEntity(absChest);
            chestBe.setItem(0, new ItemStack(Items.COBBLESTONE, 10));

            ServerPlayer player = helper.makeMockServerPlayerInLevel();
            player.setPos(absChest.getX() + 0.5, absChest.getY(), absChest.getZ() + 2.5);
            player.getInventory().setItem(9, new ItemStack(Items.COBBLESTONE, 20));

            QuickStackService.Result result = QuickStackService.execute(player);
            helper.assertTrue(result.itemsMoved() == 0, Component.literal("Opt-out chest must not receive items"));
            helper.assertTrue(player.getInventory().getItem(9).getCount() == 20, Component.literal("Player stack must remain untouched"));
            helper.succeed();
        } finally {
            MagicStorageConfigManager.setInMemory(backup);
        }
    }

    @GameTest(maxTicks = 40)
    public void doubleChestToggleSyncsBothHalves(GameTestHelper helper) {
        MagicStorageConfig backup = MagicStorageConfigManager.get().copy();
        try {
            MagicStorageConfigManager.setInMemory(MagicStorageConfig.defaults());
            BlockPos relLeft = new BlockPos(1, 1, 1);
            BlockPos relRight = new BlockPos(2, 1, 1);

            helper.setBlock(relLeft, Blocks.CHEST.defaultBlockState()
                .setValue(ChestBlock.FACING, Direction.SOUTH)
                .setValue(ChestBlock.TYPE, ChestType.RIGHT));
            helper.setBlock(relRight, Blocks.CHEST.defaultBlockState()
                .setValue(ChestBlock.FACING, Direction.SOUTH)
                .setValue(ChestBlock.TYPE, ChestType.LEFT));

            ServerLevel level = helper.getLevel();
            BlockPos absLeft = helper.absolutePos(relLeft);
            BlockPos absRight = helper.absolutePos(relRight);

            helper.assertFalse(ChestOptInHelper.isOptedIn(level, absLeft), Component.literal("Double chest starts opt-out"));
            helper.assertTrue(ChestOptInHelper.setOptedIn(level, absLeft, true), Component.literal("setOptedIn must succeed"));
            helper.assertTrue(ChestOptInHelper.isOptedIn(level, absLeft), Component.literal("Left half must be opted-in"));
            helper.assertTrue(ChestOptInHelper.isOptedIn(level, absRight), Component.literal("Right half must be opted-in"));

            Container container = ChestBlock.getContainer((ChestBlock) Blocks.CHEST, level.getBlockState(absLeft), level, absLeft, false);
            container.setItem(0, new ItemStack(Items.OAK_PLANKS, 50));

            ServerPlayer player = helper.makeMockServerPlayerInLevel();
            player.setPos(absLeft.getX() + 0.5, absLeft.getY(), absLeft.getZ() + 2.5);
            player.getInventory().setItem(9, new ItemStack(Items.OAK_PLANKS, 30));

            QuickStackService.Result result = QuickStackService.execute(player);
            helper.assertTrue(result.itemsMoved() == 30, Component.literal("Expected 30 planks moved, got " + result.itemsMoved()));
            helper.assertTrue(result.containersTouched() == 1, Component.literal("Double chest must count as 1 container"));
            helper.assertTrue(container.getItem(0).getCount() == 64, Component.literal("Slot 0 must top off to 64"));
            helper.assertTrue(container.getItem(1).getCount() == 16, Component.literal("Slot 1 must receive overflow 16"));

            helper.assertTrue(ChestOptInHelper.setOptedIn(level, absRight, false), Component.literal("Toggle OFF from right half must succeed"));
            helper.assertFalse(ChestOptInHelper.isOptedIn(level, absLeft), Component.literal("Both halves must now be OFF"));
            helper.assertFalse(ChestOptInHelper.isOptedIn(level, absRight), Component.literal("Both halves must now be OFF"));
            helper.succeed();
        } finally {
            MagicStorageConfigManager.setInMemory(backup);
        }
    }

    @GameTest(maxTicks = 40)
    public void quickStackRespectsRadiusAndHotbarProtection(GameTestHelper helper) {
        MagicStorageConfig backup = MagicStorageConfigManager.get().copy();
        try {
            MagicStorageConfig cfg = MagicStorageConfig.defaults();
            cfg.radius = 4;
            cfg.excludeHotbar = true;
            MagicStorageConfigManager.setInMemory(cfg);

            ServerLevel level = helper.getLevel();
            BlockPos relNear = new BlockPos(1, 1, 1);
            BlockPos relFar = new BlockPos(1, 1, 8);
            helper.setBlock(relNear, Blocks.TRAPPED_CHEST);
            helper.setBlock(relFar, Blocks.CHEST);

            BlockPos absNear = helper.absolutePos(relNear);
            BlockPos absFar = helper.absolutePos(relFar);

            ChestOptInHelper.setOptedIn(level, absNear, true);
            ChestOptInHelper.setOptedIn(level, absFar, true);

            ((ChestBlockEntity) level.getBlockEntity(absNear)).setItem(0, new ItemStack(Items.IRON_INGOT, 10));
            ((ChestBlockEntity) level.getBlockEntity(absFar)).setItem(0, new ItemStack(Items.GOLD_INGOT, 10));

            ServerPlayer player = helper.makeMockServerPlayerInLevel();
            player.setPos(absNear.getX() + 0.5, absNear.getY(), absNear.getZ() + 2.0);
            player.getInventory().setItem(0, new ItemStack(Items.IRON_INGOT, 12));
            player.getInventory().setItem(9, new ItemStack(Items.IRON_INGOT, 15));
            player.getInventory().setItem(10, new ItemStack(Items.GOLD_INGOT, 8));

            QuickStackService.Result result = QuickStackService.execute(player);
            helper.assertTrue(result.itemsMoved() == 15, Component.literal("Expected 15 iron moved, got " + result.itemsMoved()));
            helper.assertTrue(player.getInventory().getItem(0).getCount() == 12, Component.literal("Hotbar iron must stay protected"));
            helper.assertTrue(player.getInventory().getItem(9).isEmpty(), Component.literal("Main iron must be deposited"));
            helper.assertTrue(player.getInventory().getItem(10).getCount() == 8, Component.literal("Far chest gold must not be moved"));
            helper.assertTrue(((ChestBlockEntity) level.getBlockEntity(absNear)).getItem(0).getCount() == 25, Component.literal("Near trapped chest must have 25 iron"));
            helper.succeed();
        } finally {
            MagicStorageConfigManager.setInMemory(backup);
        }
    }

    @GameTest(maxTicks = 40)
    public void quickStackSkipsBlockedChest(GameTestHelper helper) {
        MagicStorageConfig backup = MagicStorageConfigManager.get().copy();
        try {
            MagicStorageConfigManager.setInMemory(MagicStorageConfig.defaults());
            BlockPos relChest = new BlockPos(1, 1, 1);
            BlockPos relBlocker = new BlockPos(1, 2, 1);
            helper.setBlock(relChest, Blocks.CHEST);
            helper.setBlock(relBlocker, Blocks.STONE);

            ServerLevel level = helper.getLevel();
            BlockPos absChest = helper.absolutePos(relChest);
            ChestOptInHelper.setOptedIn(level, absChest, true);
            ((ChestBlockEntity) level.getBlockEntity(absChest)).setItem(0, new ItemStack(Items.DIRT, 5));

            ServerPlayer player = helper.makeMockServerPlayerInLevel();
            player.setPos(absChest.getX() + 0.5, absChest.getY(), absChest.getZ() + 2.0);
            player.getInventory().setItem(9, new ItemStack(Items.DIRT, 10));

            QuickStackService.Result result = QuickStackService.execute(player);
            helper.assertTrue(result.itemsMoved() == 0, Component.literal("Blocked chest must be skipped"));
            helper.assertTrue(player.getInventory().getItem(9).getCount() == 10, Component.literal("Player dirt must remain untouched"));
            helper.succeed();
        } finally {
            MagicStorageConfigManager.setInMemory(backup);
        }
    }

    @GameTest(maxTicks = 40)
    public void quickStackRespectsItemComponents(GameTestHelper helper) {
        MagicStorageConfig backup = MagicStorageConfigManager.get().copy();
        try {
            MagicStorageConfigManager.setInMemory(MagicStorageConfig.defaults());
            BlockPos relChest = new BlockPos(1, 1, 1);
            helper.setBlock(relChest, Blocks.CHEST);

            ServerLevel level = helper.getLevel();
            BlockPos absChest = helper.absolutePos(relChest);
            ChestOptInHelper.setOptedIn(level, absChest, true);

            ItemStack namedSword = new ItemStack(Items.DIAMOND_SWORD, 1);
            namedSword.set(DataComponents.CUSTOM_NAME, Component.literal("Excalibur"));
            ((ChestBlockEntity) level.getBlockEntity(absChest)).setItem(0, namedSword);

            ServerPlayer player = helper.makeMockServerPlayerInLevel();
            player.setPos(absChest.getX() + 0.5, absChest.getY(), absChest.getZ() + 2.0);
            player.getInventory().setItem(9, new ItemStack(Items.DIAMOND_SWORD, 1));
            ItemStack matchingNamed = new ItemStack(Items.DIAMOND_SWORD, 1);
            matchingNamed.set(DataComponents.CUSTOM_NAME, Component.literal("Excalibur"));
            player.getInventory().setItem(10, matchingNamed);

            QuickStackService.Result result = QuickStackService.execute(player);
            helper.assertTrue(result.itemsMoved() == 1, Component.literal("Only exact component-matching sword should move"));
            helper.assertTrue(player.getInventory().getItem(9).getCount() == 1, Component.literal("Plain sword must remain in inventory"));
            helper.assertTrue(player.getInventory().getItem(10).isEmpty(), Component.literal("Matching named sword must be deposited"));
            helper.succeed();
        } finally {
            MagicStorageConfigManager.setInMemory(backup);
        }
    }

    @GameTest(maxTicks = 40)
    public void extraContainersDisabledByDefault(GameTestHelper helper) {
        MagicStorageConfig backup = MagicStorageConfigManager.get().copy();
        try {
            MagicStorageConfigManager.setInMemory(MagicStorageConfig.defaults());
            BlockPos relBarrel = new BlockPos(1, 1, 1);
            BlockPos relEnder = new BlockPos(2, 1, 1);
            BlockPos relCopper = new BlockPos(3, 1, 1);
            BlockPos relShulker = new BlockPos(4, 1, 1);
            helper.setBlock(relBarrel, Blocks.BARREL);
            helper.setBlock(relEnder, Blocks.ENDER_CHEST);
            helper.setBlock(relCopper, Blocks.COPPER_CHEST.asList().getFirst());
            helper.setBlock(relShulker, Blocks.SHULKER_BOX);

            ServerLevel level = helper.getLevel();
            helper.assertTrue(StorageContainerRegistry.findAdapter(level, helper.absolutePos(relBarrel)).isEmpty(), Component.literal("Barrel must be disabled by default"));
            helper.assertTrue(StorageContainerRegistry.findAdapter(level, helper.absolutePos(relEnder)).isEmpty(), Component.literal("Ender chest must always be unsupported"));
            helper.assertTrue(StorageContainerRegistry.findAdapter(level, helper.absolutePos(relCopper)).isEmpty(), Component.literal("Copper chest must be disabled by default"));
            helper.assertTrue(StorageContainerRegistry.findAdapter(level, helper.absolutePos(relShulker)).isEmpty(), Component.literal("Shulker box must be disabled by default"));
            helper.succeed();
        } finally {
            MagicStorageConfigManager.setInMemory(backup);
        }
    }

    @GameTest(maxTicks = 40)
    public void copperChestDoubleAndWeatheringPreservesOptIn(GameTestHelper helper) {
        MagicStorageConfig backup = MagicStorageConfigManager.get().copy();
        try {
            MagicStorageConfig cfg = MagicStorageConfig.defaults();
            cfg.enableCopperChests = true;
            MagicStorageConfigManager.setInMemory(cfg);

            Block copperBlock = Blocks.COPPER_CHEST.weathering().unaffected();
            Block exposedBlock = Blocks.COPPER_CHEST.weathering().exposed();

            BlockPos relLeft = new BlockPos(1, 1, 1);
            BlockPos relRight = new BlockPos(2, 1, 1);
            helper.setBlock(relLeft, copperBlock.defaultBlockState()
                .setValue(ChestBlock.FACING, Direction.SOUTH)
                .setValue(ChestBlock.TYPE, ChestType.RIGHT));
            helper.setBlock(relRight, copperBlock.defaultBlockState()
                .setValue(ChestBlock.FACING, Direction.SOUTH)
                .setValue(ChestBlock.TYPE, ChestType.LEFT));

            ServerLevel level = helper.getLevel();
            BlockPos absLeft = helper.absolutePos(relLeft);
            BlockPos absRight = helper.absolutePos(relRight);

            helper.assertFalse(ChestOptInHelper.isOptedIn(level, absLeft), Component.literal("Copper chest must start opt-out"));
            helper.assertTrue(ChestOptInHelper.setOptedIn(level, absLeft, true), Component.literal("Copper chest opt-in must succeed"));
            helper.assertTrue(ChestOptInHelper.isOptedIn(level, absRight), Component.literal("Connected copper half must sync ON"));

            Container container = ChestBlock.getContainer((ChestBlock) copperBlock, level.getBlockState(absLeft), level, absLeft, false);
            container.setItem(0, new ItemStack(Items.COPPER_INGOT, 12));

            ServerPlayer player = helper.makeMockServerPlayerInLevel();
            player.setPos(absLeft.getX() + 0.5, absLeft.getY(), absLeft.getZ() + 2.0);
            player.getInventory().setItem(9, new ItemStack(Items.COPPER_INGOT, 18));

            QuickStackService.Result result = QuickStackService.execute(player);
            helper.assertTrue(result.itemsMoved() == 18, Component.literal("Expected 18 copper ingots moved, got " + result.itemsMoved()));
            helper.assertTrue(container.getItem(0).getCount() == 30, Component.literal("Double copper chest must contain 30 ingots"));

            // Simulate weathering transition on both halves and verify opt-in flag survives!
            level.setBlockAndUpdate(absLeft, exposedBlock.defaultBlockState()
                .setValue(ChestBlock.FACING, Direction.SOUTH)
                .setValue(ChestBlock.TYPE, ChestType.RIGHT));
            level.setBlockAndUpdate(absRight, exposedBlock.defaultBlockState()
                .setValue(ChestBlock.FACING, Direction.SOUTH)
                .setValue(ChestBlock.TYPE, ChestType.LEFT));

            helper.assertTrue(ChestOptInHelper.isOptedIn(level, absLeft), Component.literal("Weathering copper chest must preserve opt-in"));
            helper.assertTrue(ChestOptInHelper.isOptedIn(level, absRight), Component.literal("Weathering copper chest partner must preserve opt-in"));
            helper.succeed();
        } finally {
            MagicStorageConfigManager.setInMemory(backup);
        }
    }

    @GameTest(maxTicks = 40)
    public void barrelQuickStackWorksEvenWhenSurrounded(GameTestHelper helper) {
        MagicStorageConfig backup = MagicStorageConfigManager.get().copy();
        try {
            MagicStorageConfig cfg = MagicStorageConfig.defaults();
            cfg.enableBarrels = true;
            MagicStorageConfigManager.setInMemory(cfg);

            BlockPos relBarrel = new BlockPos(1, 1, 1);
            BlockPos relAbove = new BlockPos(1, 2, 1);
            helper.setBlock(relBarrel, Blocks.BARREL);
            helper.setBlock(relAbove, Blocks.STONE);

            ServerLevel level = helper.getLevel();
            BlockPos absBarrel = helper.absolutePos(relBarrel);
            helper.assertTrue(ChestOptInHelper.setOptedIn(level, absBarrel, true), Component.literal("Barrel opt-in must succeed"));

            BarrelBlockEntity barrelBe = (BarrelBlockEntity) level.getBlockEntity(absBarrel);
            barrelBe.setItem(0, new ItemStack(Items.SPRUCE_PLANKS, 8));

            ServerPlayer player = helper.makeMockServerPlayerInLevel();
            player.setPos(absBarrel.getX() + 0.5, absBarrel.getY(), absBarrel.getZ() + 2.0);
            player.getInventory().setItem(9, new ItemStack(Items.SPRUCE_PLANKS, 24));

            QuickStackService.Result result = QuickStackService.execute(player);
            helper.assertTrue(result.itemsMoved() == 24, Component.literal("Surrounded barrel must still accept Quick Stack"));
            helper.assertTrue(barrelBe.getItem(0).getCount() == 32, Component.literal("Barrel must contain 32 spruce planks"));
            helper.succeed();
        } finally {
            MagicStorageConfigManager.setInMemory(backup);
        }
    }

    @GameTest(maxTicks = 40)
    public void shulkerBoxQuickStackRespectsObstructionAndAntiNesting(GameTestHelper helper) {
        MagicStorageConfig backup = MagicStorageConfigManager.get().copy();
        try {
            MagicStorageConfig cfg = MagicStorageConfig.defaults();
            cfg.enableShulkerBoxes = true;
            MagicStorageConfigManager.setInMemory(cfg);

            BlockPos relOpenShulker = new BlockPos(1, 1, 1);
            BlockPos relBlockedShulker = new BlockPos(3, 1, 1);
            BlockPos relBlocker = new BlockPos(3, 2, 1);

            helper.setBlock(relOpenShulker, Blocks.DYED_SHULKER_BOX.pick(DyeColor.LIGHT_BLUE).defaultBlockState().setValue(ShulkerBoxBlock.FACING, Direction.UP));
            helper.setBlock(relBlockedShulker, Blocks.DYED_SHULKER_BOX.pick(DyeColor.RED).defaultBlockState().setValue(ShulkerBoxBlock.FACING, Direction.UP));
            helper.setBlock(relBlocker, Blocks.STONE);

            ServerLevel level = helper.getLevel();
            BlockPos absOpen = helper.absolutePos(relOpenShulker);
            BlockPos absBlocked = helper.absolutePos(relBlockedShulker);

            helper.assertTrue(ChestOptInHelper.setOptedIn(level, absOpen, true), Component.literal("Open shulker opt-in must succeed"));
            helper.assertTrue(ChestOptInHelper.setOptedIn(level, absBlocked, true), Component.literal("Blocked shulker opt-in must succeed"));

            ShulkerBoxBlockEntity openBe = (ShulkerBoxBlockEntity) level.getBlockEntity(absOpen);
            ShulkerBoxBlockEntity blockedBe = (ShulkerBoxBlockEntity) level.getBlockEntity(absBlocked);
            openBe.setItem(0, new ItemStack(Items.DIAMOND, 5));
            // Artificially put a shulker item in slot 1 to verify anti-nesting still rejects stacking another shulker
            openBe.setItem(1, new ItemStack(Items.SHULKER_BOX, 1));
            blockedBe.setItem(0, new ItemStack(Items.EMERALD, 5));

            ServerPlayer player = helper.makeMockServerPlayerInLevel();
            player.setPos(absOpen.getX() + 1.0, absOpen.getY(), absOpen.getZ() + 2.0);
            player.getInventory().setItem(9, new ItemStack(Items.DIAMOND, 10));
            player.getInventory().setItem(10, new ItemStack(Items.EMERALD, 10));
            player.getInventory().setItem(11, new ItemStack(Items.SHULKER_BOX, 1));

            QuickStackService.Result result = QuickStackService.execute(player);
            helper.assertTrue(result.itemsMoved() == 10, Component.literal("Expected only 10 diamonds moved into open shulker, got " + result.itemsMoved()));
            helper.assertTrue(openBe.getItem(0).getCount() == 15, Component.literal("Open shulker must have 15 diamonds"));
            helper.assertTrue(player.getInventory().getItem(9).isEmpty(), Component.literal("Player diamonds must be deposited"));
            helper.assertTrue(player.getInventory().getItem(10).getCount() == 10, Component.literal("Blocked shulker must not receive emeralds"));
            helper.assertTrue(player.getInventory().getItem(11).getCount() == 1, Component.literal("Shulker box item must NEVER nest inside a shulker box"));
            helper.succeed();
        } finally {
            MagicStorageConfigManager.setInMemory(backup);
        }
    }

    @GameTest(maxTicks = 40)
    public void disablingContainerTypePreservesSavedOptIn(GameTestHelper helper) {
        MagicStorageConfig backup = MagicStorageConfigManager.get().copy();
        try {
            MagicStorageConfig cfg = MagicStorageConfig.defaults();
            cfg.enableBarrels = true;
            MagicStorageConfigManager.setInMemory(cfg);

            BlockPos relBarrel = new BlockPos(1, 1, 1);
            helper.setBlock(relBarrel, Blocks.BARREL);
            ServerLevel level = helper.getLevel();
            BlockPos absBarrel = helper.absolutePos(relBarrel);

            helper.assertTrue(ChestOptInHelper.setOptedIn(level, absBarrel, true), Component.literal("Initial barrel opt-in must succeed"));
            BarrelBlockEntity barrelBe = (BarrelBlockEntity) level.getBlockEntity(absBarrel);
            barrelBe.setItem(0, new ItemStack(Items.COAL, 4));

            // Disable barrels in config -> Quick Stack ignores barrel
            cfg = cfg.copy();
            cfg.enableBarrels = false;
            MagicStorageConfigManager.setInMemory(cfg);

            ServerPlayer player = helper.makeMockServerPlayerInLevel();
            player.setPos(absBarrel.getX() + 0.5, absBarrel.getY(), absBarrel.getZ() + 2.0);
            player.getInventory().setItem(9, new ItemStack(Items.COAL, 10));

            QuickStackService.Result disabledResult = QuickStackService.execute(player);
            helper.assertTrue(disabledResult.itemsMoved() == 0, Component.literal("Disabled barrel type must be ignored"));

            // Re-enable barrels -> previously saved opt-in immediately works without re-toggling!
            cfg = cfg.copy();
            cfg.enableBarrels = true;
            MagicStorageConfigManager.setInMemory(cfg);

            QuickStackService.Result reenabledResult = QuickStackService.execute(player);
            helper.assertTrue(reenabledResult.itemsMoved() == 10, Component.literal("Re-enabled barrel must restore saved opt-in state"));
            helper.assertTrue(barrelBe.getItem(0).getCount() == 14, Component.literal("Barrel must now hold 14 coal"));
            helper.succeed();
        } finally {
            MagicStorageConfigManager.setInMemory(backup);
        }
    }
}
