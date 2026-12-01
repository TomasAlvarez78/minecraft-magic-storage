package com.magicstorage.gametest;

import com.magicstorage.client.MagicStorageKeybinds;
import com.magicstorage.client.ui.MagicStorageConfigScreen;
import com.magicstorage.config.MagicStorageConfig;
import com.magicstorage.config.MagicStorageConfigManager;
import com.magicstorage.storage.ChestOptInHelper;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.concurrent.atomic.AtomicReference;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.state.properties.ChestType;

/**
 * Automated Minecraft 26.3 Client GameTest verifying 3D chest highlighting,
 * chest & shulker opt-in toggle UI, inventory Quick Stack button & end-to-end item stacking,
 * extra containers (Copper Chest, Barrel, Shulker Box), and the 2-column Magic Storage config screen.
 */
@SuppressWarnings("UnstableApiUsage")
public final class MagicStorageClientGameTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        MagicStorageConfig backup = MagicStorageConfigManager.get().copy();
        try {
            MagicStorageConfigManager.setInMemory(MagicStorageConfig.defaults());

            try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
                singleplayer.getConnection().waitForChunksRender();

                AtomicReference<BlockPos> singleOptedInRef = new AtomicReference<>();
                AtomicReference<BlockPos> doubleLeftRef = new AtomicReference<>();
                AtomicReference<BlockPos> singleOptOutRef = new AtomicReference<>();

                singleplayer.getServer().runOnServer(server -> {
                    ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                    ServerLevel level = player.level();
                    player.setGameMode(GameType.SURVIVAL);

                    BlockPos base = player.blockPosition();
                    for (int dx = -4; dx <= 4; dx++) {
                        for (int dz = -1; dz <= 5; dz++) {
                            level.setBlockAndUpdate(base.offset(dx, -1, dz), Blocks.SMOOTH_STONE.defaultBlockState());
                            for (int dy = 0; dy <= 3; dy++) {
                                level.setBlockAndUpdate(base.offset(dx, dy, dz), Blocks.AIR.defaultBlockState());
                            }
                        }
                    }

                    // 1. Opted-in single wooden chest on the left
                    BlockPos singleOptIn = base.offset(-2, 0, 3);
                    level.setBlockAndUpdate(singleOptIn, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH));
                    ChestOptInHelper.setOptedIn(level, singleOptIn, true);
                    ((ChestBlockEntity) level.getBlockEntity(singleOptIn)).setItem(0, new ItemStack(Items.COBBLESTONE, 12));
                    singleOptedInRef.set(singleOptIn);

                    // 2. Opted-in double wooden chest in the center
                    BlockPos dblRight = base.offset(0, 0, 3);
                    BlockPos dblLeft = base.offset(1, 0, 3);
                    level.setBlockAndUpdate(dblRight, Blocks.CHEST.defaultBlockState()
                        .setValue(ChestBlock.FACING, Direction.NORTH)
                        .setValue(ChestBlock.TYPE, ChestType.LEFT));
                    level.setBlockAndUpdate(dblLeft, Blocks.CHEST.defaultBlockState()
                        .setValue(ChestBlock.FACING, Direction.NORTH)
                        .setValue(ChestBlock.TYPE, ChestType.RIGHT));
                    ChestOptInHelper.setOptedIn(level, dblRight, true);
                    ((ChestBlockEntity) level.getBlockEntity(dblRight)).setItem(0, new ItemStack(Items.OAK_PLANKS, 8));
                    doubleLeftRef.set(dblRight);

                    // 3. Opt-out wooden chest on the right
                    BlockPos optOutPos = base.offset(2, 0, 2);
                    level.setBlockAndUpdate(optOutPos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH));
                    ((ChestBlockEntity) level.getBlockEntity(optOutPos)).setItem(0, new ItemStack(Items.IRON_INGOT, 4));
                    singleOptOutRef.set(optOutPos);

                    player.getInventory().clearContent();
                    player.getInventory().setItem(0, new ItemStack(Items.COBBLESTONE, 16));
                    player.getInventory().setItem(9, new ItemStack(Items.COBBLESTONE, 20));
                    player.getInventory().setItem(10, new ItemStack(Items.OAK_PLANKS, 10));
                    player.getInventory().setItem(11, new ItemStack(Items.IRON_INGOT, 6));
                    player.inventoryMenu.broadcastChanges();
                });

                context.waitTicks(10);
                context.runOnClient(client -> client.gui.toastManager().clear());

                // Screenshot 1: 3D highlight on opted-in single + double chests
                context.getInput().lookAt(doubleLeftRef.get());
                context.waitTicks(5);
                context.runOnClient(client -> client.gui.toastManager().clear());
                context.takeScreenshot("01_chest_highlight_in_radius");

                // Open the opt-out chest, verify Magic Storage: OFF button, click to enable -> ON
                context.getInput().lookAt(singleOptOutRef.get());
                context.waitTicks(4);
                context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_RIGHT);
                context.waitForScreen(ContainerScreen.class);
                context.waitTicks(6);
                context.runOnClient(client -> client.gui.toastManager().clear());
                context.takeScreenshot("02_chest_screen_opt_in_off");

                context.clickScreenButton("Magic Storage: OFF");
                context.waitTicks(6);
                boolean nowOptedIn = singleplayer.getServer().computeOnServer(server -> {
                    ServerLevel level = server.getPlayerList().getPlayers().getFirst().level();
                    return ChestOptInHelper.isOptedIn(level, singleOptOutRef.get());
                });
                if (!nowOptedIn) {
                    throw new AssertionError("Clicking 'Magic Storage: OFF' did not enable opt-in on server!");
                }
                context.runOnClient(client -> client.gui.toastManager().clear());
                context.takeScreenshot("03_chest_screen_opt_in_on");

                context.getInput().pressKey(InputConstants.KEY_ESCAPE);
                context.waitTicks(4);

                // Open player inventory, screenshot Quick Stack button, click it, verify items stacked!
                context.getInput().pressKey(options -> options.keyInventory);
                context.waitForScreen(InventoryScreen.class);
                context.waitTicks(4);
                context.runOnClient(client -> client.gui.toastManager().clear());
                context.takeScreenshot("04_inventory_quick_stack_button");

                context.clickScreenButton("Quick Stack");
                context.waitTicks(8);

                boolean verifiedStacking = singleplayer.getServer().computeOnServer(server -> {
                    ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                    boolean hotbarSafe = player.getInventory().getItem(0).getCount() == 16;
                    boolean mainEmpty = player.getInventory().getItem(9).isEmpty()
                        && player.getInventory().getItem(10).isEmpty()
                        && player.getInventory().getItem(11).isEmpty();
                    return hotbarSafe && mainEmpty;
                });
                if (!verifiedStacking) {
                    throw new AssertionError("Quick Stack button did not deposit all matching main-inventory items while protecting hotbar!");
                }

                context.getInput().pressKey(InputConstants.KEY_ESCAPE);
                context.waitTicks(4);

                // Screenshot 5: Updated 2-column Config Screen (extra containers OFF by default)
                context.getInput().pressKey(MagicStorageKeybinds.openConfigKey);
                context.waitForScreen(MagicStorageConfigScreen.class);
                context.waitTicks(4);
                context.runOnClient(client -> client.gui.toastManager().clear());
                context.takeScreenshot("05_config_screen");

                context.getInput().pressKey(InputConstants.KEY_ESCAPE);
                context.waitTicks(4);

                // Phase 2: Enable Copper Chests, Barrels, and Shulker Boxes & verify UI + 3D highlighting!
                MagicStorageConfig enabledExtras = MagicStorageConfig.defaults();
                enabledExtras.enableCopperChests = true;
                enabledExtras.enableBarrels = true;
                enabledExtras.enableShulkerBoxes = true;
                MagicStorageConfigManager.setInMemory(enabledExtras);

                AtomicReference<BlockPos> barrelPosRef = new AtomicReference<>();
                AtomicReference<BlockPos> shulkerPosRef = new AtomicReference<>();

                singleplayer.getServer().runOnServer(server -> {
                    ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                    ServerLevel level = player.level();
                    BlockPos base = player.blockPosition();

                    for (int dx = -4; dx <= 4; dx++) {
                        for (int dz = 1; dz <= 4; dz++) {
                            level.setBlockAndUpdate(base.offset(dx, 0, dz), Blocks.AIR.defaultBlockState());
                        }
                    }

                    // Copper Chest (left, opted-in)
                    BlockPos copperPos = base.offset(-2, 0, 3);
                    level.setBlockAndUpdate(copperPos, Blocks.COPPER_CHEST.weathering().unaffected().defaultBlockState()
                        .setValue(ChestBlock.FACING, Direction.NORTH));
                    ChestOptInHelper.setOptedIn(level, copperPos, true);
                    ((ChestBlockEntity) level.getBlockEntity(copperPos)).setItem(0, new ItemStack(Items.COPPER_INGOT, 4));

                    // Barrel (center, opted-in)
                    BlockPos barrelPos = base.offset(0, 0, 3);
                    level.setBlockAndUpdate(barrelPos, Blocks.BARREL.defaultBlockState());
                    ChestOptInHelper.setOptedIn(level, barrelPos, true);
                    ((BarrelBlockEntity) level.getBlockEntity(barrelPos)).setItem(0, new ItemStack(Items.SPRUCE_PLANKS, 4));
                    barrelPosRef.set(barrelPos);

                    // Light Blue Shulker Box (right, starts OFF so we toggle it ON via ShulkerBoxScreen!)
                    BlockPos shulkerPos = base.offset(2, 0, 2);
                    level.setBlockAndUpdate(shulkerPos, Blocks.DYED_SHULKER_BOX.pick(DyeColor.LIGHT_BLUE).defaultBlockState()
                        .setValue(ShulkerBoxBlock.FACING, Direction.UP));
                    ((ShulkerBoxBlockEntity) level.getBlockEntity(shulkerPos)).setItem(0, new ItemStack(Items.DIAMOND, 2));
                    shulkerPosRef.set(shulkerPos);
                });

                context.waitTicks(8);

                // Open ShulkerBoxScreen, toggle Magic Storage OFF -> ON, screenshot ShulkerBoxScreen
                context.getInput().lookAt(shulkerPosRef.get());
                context.waitTicks(4);
                context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_RIGHT);
                context.waitForScreen(ShulkerBoxScreen.class);
                context.waitTicks(6);
                context.clickScreenButton("Magic Storage: OFF");
                context.waitTicks(6);
                boolean shulkerOptedIn = singleplayer.getServer().computeOnServer(server -> {
                    ServerLevel level = server.getPlayerList().getPlayers().getFirst().level();
                    return ChestOptInHelper.isOptedIn(level, shulkerPosRef.get());
                });
                if (!shulkerOptedIn) {
                    throw new AssertionError("Clicking 'Magic Storage: OFF' inside ShulkerBoxScreen did not enable opt-in!");
                }
                context.runOnClient(client -> client.gui.toastManager().clear());
                context.takeScreenshot("06_shulker_screen_opt_in_on");

                context.getInput().pressKey(InputConstants.KEY_ESCAPE);
                context.waitTicks(6);

                // Screenshot 7: Copper Chest, Barrel, and Shulker Box all highlighted in 3D together!
                context.getInput().lookAt(barrelPosRef.get());
                context.waitTicks(6);
                context.runOnClient(client -> client.gui.toastManager().clear());
                context.takeScreenshot("07_extra_containers_highlight");
            }
        } finally {
            MagicStorageConfigManager.setInMemory(backup);
        }
    }
}
