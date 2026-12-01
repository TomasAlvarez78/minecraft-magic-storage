package com.magicstorage.command;

import com.magicstorage.config.MagicStorageConfig;
import com.magicstorage.config.MagicStorageConfigManager;
import com.magicstorage.logic.QuickStackService;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * Registers the {@code /magicstorage} command suite.
 */
public final class MagicStorageCommands {
    private MagicStorageCommands() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> registerCommands(dispatcher));
    }

    private static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("magicstorage")
            .then(Commands.literal("status")
                .executes(ctx -> {
                    MagicStorageConfig cfg = MagicStorageConfigManager.get();
                    ctx.getSource().sendSuccess(() -> Component.literal(
                        "Magic Storage — Radius: " + cfg.radius
                            + " blocks | Exclude Hotbar: " + cfg.excludeHotbar
                            + " | Highlight: " + cfg.highlightEnabled
                            + " (#" + cfg.formatHighlightColorHex() + ")"
                            + " | Sound: " + cfg.playFeedbackSound
                            + " | Extra Containers [Copper: " + cfg.enableCopperChests
                            + ", Barrels: " + cfg.enableBarrels
                            + ", Shulkers: " + cfg.enableShulkerBoxes + "]"
                    ), false);
                    return 1;
                }))
            .then(Commands.literal("quickstack")
                .executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    QuickStackService.Result result = QuickStackService.execute(player);
                    return result.itemsMoved();
                }))
            .then(Commands.literal("radius")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.argument("blocks", IntegerArgumentType.integer(MagicStorageConfig.MIN_RADIUS, MagicStorageConfig.MAX_RADIUS))
                    .executes(ctx -> {
                        int radius = IntegerArgumentType.getInteger(ctx, "blocks");
                        MagicStorageConfig next = MagicStorageConfigManager.get().copy();
                        next.radius = radius;
                        MagicStorageConfigManager.updateAndSave(next);
                        ctx.getSource().sendSuccess(() -> Component.literal("Magic Storage radius set to " + next.radius + " blocks."), true);
                        return next.radius;
                    })))
            .then(Commands.literal("excludeHotbar")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.argument("enabled", BoolArgumentType.bool())
                    .executes(ctx -> {
                        boolean enabled = BoolArgumentType.getBool(ctx, "enabled");
                        MagicStorageConfig next = MagicStorageConfigManager.get().copy();
                        next.excludeHotbar = enabled;
                        MagicStorageConfigManager.updateAndSave(next);
                        ctx.getSource().sendSuccess(() -> Component.literal("Magic Storage excludeHotbar set to " + enabled + "."), true);
                        return 1;
                    })))
            .then(Commands.literal("highlight")
                .then(Commands.argument("enabled", BoolArgumentType.bool())
                    .executes(ctx -> {
                        boolean enabled = BoolArgumentType.getBool(ctx, "enabled");
                        MagicStorageConfig next = MagicStorageConfigManager.get().copy();
                        next.highlightEnabled = enabled;
                        MagicStorageConfigManager.updateAndSave(next);
                        ctx.getSource().sendSuccess(() -> Component.literal("Magic Storage chest highlight set to " + enabled + "."), false);
                        return 1;
                    })))
            .then(Commands.literal("containers")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("copper_chests")
                    .then(Commands.argument("enabled", BoolArgumentType.bool())
                        .executes(ctx -> {
                            boolean enabled = BoolArgumentType.getBool(ctx, "enabled");
                            MagicStorageConfig next = MagicStorageConfigManager.get().copy();
                            next.enableCopperChests = enabled;
                            MagicStorageConfigManager.updateAndSave(next);
                            ctx.getSource().sendSuccess(() -> Component.literal("Magic Storage Copper Chests set to " + enabled + "."), true);
                            return 1;
                        })))
                .then(Commands.literal("barrels")
                    .then(Commands.argument("enabled", BoolArgumentType.bool())
                        .executes(ctx -> {
                            boolean enabled = BoolArgumentType.getBool(ctx, "enabled");
                            MagicStorageConfig next = MagicStorageConfigManager.get().copy();
                            next.enableBarrels = enabled;
                            MagicStorageConfigManager.updateAndSave(next);
                            ctx.getSource().sendSuccess(() -> Component.literal("Magic Storage Barrels set to " + enabled + "."), true);
                            return 1;
                        })))
                .then(Commands.literal("shulker_boxes")
                    .then(Commands.argument("enabled", BoolArgumentType.bool())
                        .executes(ctx -> {
                            boolean enabled = BoolArgumentType.getBool(ctx, "enabled");
                            MagicStorageConfig next = MagicStorageConfigManager.get().copy();
                            next.enableShulkerBoxes = enabled;
                            MagicStorageConfigManager.updateAndSave(next);
                            ctx.getSource().sendSuccess(() -> Component.literal("Magic Storage Shulker Boxes set to " + enabled + "."), true);
                            return 1;
                        }))))
            .then(Commands.literal("reset")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .executes(ctx -> {
                    MagicStorageConfig defaults = MagicStorageConfig.defaults();
                    MagicStorageConfigManager.updateAndSave(defaults);
                    ctx.getSource().sendSuccess(() -> Component.literal("Magic Storage settings reset to defaults."), true);
                    return 1;
                }))
        );
    }
}
