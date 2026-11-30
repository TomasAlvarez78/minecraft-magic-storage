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
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.properties.ChestType;

/**
 * Automated Minecraft 26.3 Client GameTest verifying 3D chest highlighting,
 * chest opt-in toggle UI, inventory Quick Stack button & end-to-end item stacking,
 * and the native Magic Storage config screen with screenshot captures.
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
                    // Clear a small flat showcase pad right in front of the player (south = +Z)
                    for (int dx = -4; dx <= 4; dx++) {
                        for (int dz = -1; dz <= 5; dz++) {
                            level.setBlockAndUpdate(base.offset(dx, -1, dz), Blocks.SMOOTH_STONE.defaultBlockState());
                            for (int dy = 0; dy <= 3; dy++) {
                                level.setBlockAndUpdate(base.offset(dx, dy, dz), Blocks.AIR.defaultBlockState());
                            }
                        }
                    }

                    // 1. Opted-in single chest on the left
                    BlockPos singleOptIn = base.offset(-2, 0, 3);
                    level.setBlockAndUpdate(singleOptIn, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH));
                    ChestOptInHelper.setOptedIn(level, singleOptIn, true);
                    ((ChestBlockEntity) level.getBlockEntity(singleOptIn)).setItem(0, new ItemStack(Items.COBBLESTONE, 12));
                    singleOptedInRef.set(singleOptIn);

                    // 2. Opted-in double chest in the center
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

                    // 3. Opt-out chest on the right (close enough to open directly!)
                    BlockPos optOutPos = base.offset(2, 0, 2);
                    level.setBlockAndUpdate(optOutPos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH));
                    ((ChestBlockEntity) level.getBlockEntity(optOutPos)).setItem(0, new ItemStack(Items.IRON_INGOT, 4));
                    singleOptOutRef.set(optOutPos);

                    // Seed player inventory: hotbar slot 0 protected, main inventory slots 9-11 matching items
                    player.getInventory().clearContent();
                    player.getInventory().setItem(0, new ItemStack(Items.COBBLESTONE, 16));
                    player.getInventory().setItem(9, new ItemStack(Items.COBBLESTONE, 20));
                    player.getInventory().setItem(10, new ItemStack(Items.OAK_PLANKS, 10));
                    player.getInventory().setItem(11, new ItemStack(Items.IRON_INGOT, 6));
                    player.inventoryMenu.broadcastChanges();
                });

                context.waitTicks(10);
                context.runOnClient(client -> client.gui.toastManager().clear());

                // Screenshot 1: 3D highlight on opted-in single + double chests (and NO highlight on opt-out chest)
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

                // Close chest screen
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

                // Close inventory and open Magic Storage config screen via K keybind
                context.getInput().pressKey(InputConstants.KEY_ESCAPE);
                context.waitTicks(4);

                context.getInput().pressKey(MagicStorageKeybinds.openConfigKey);
                context.waitForScreen(MagicStorageConfigScreen.class);
                context.waitTicks(4);
                context.runOnClient(client -> client.gui.toastManager().clear());
                context.takeScreenshot("05_config_screen");

                context.getInput().pressKey(InputConstants.KEY_ESCAPE);
                context.waitTicks(2);
            }
        } finally {
            MagicStorageConfigManager.setInMemory(backup);
        }
    }
}
