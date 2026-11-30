package com.magicstorage.client.render;

import com.magicstorage.config.MagicStorageConfig;
import com.magicstorage.config.MagicStorageConfigManager;
import com.magicstorage.logic.MagicStorageMath;
import com.magicstorage.storage.ChestOptInHelper;
import com.magicstorage.storage.StorageContainerAdapter;
import com.magicstorage.storage.StorageContainerRegistry;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Renders 3D highlights around opted-in Magic Storage containers while the player is within radius.
 */
public final class ChestHighlightRenderer {
    private static final double BOUNDS_INFLATE = 0.005;
    private static final float STROKE_WIDTH = 2.5f;
    private static final int STROKE_ALPHA = 0xD8 << 24;
    private static final int FILL_ALPHA = 0x34 << 24;

    private ChestHighlightRenderer() {
    }

    public static void register() {
        LevelExtractionEvents.END_EXTRACTION.register(ChestHighlightRenderer::onEndExtraction);
    }

    private static void onEndExtraction(LevelExtractionContext context) {
        MagicStorageConfig config = MagicStorageConfigManager.get();
        if (!config.highlightEnabled) {
            return;
        }

        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        ClientLevel level = context.level();
        if (player == null || level == null) {
            return;
        }

        int radius = config.radius;
        Vec3 playerRef = MagicStorageMath.getPlayerReferencePoint(player);

        int minChunkX = SectionPos.blockToSectionCoord((int) Math.floor(playerRef.x - radius));
        int maxChunkX = SectionPos.blockToSectionCoord((int) Math.floor(playerRef.x + radius));
        int minChunkZ = SectionPos.blockToSectionCoord((int) Math.floor(playerRef.z - radius));
        int maxChunkZ = SectionPos.blockToSectionCoord((int) Math.floor(playerRef.z + radius));

        int rgb = config.highlightColorRgb & 0xFFFFFF;
        GizmoStyle style = GizmoStyle.strokeAndFill(STROKE_ALPHA | rgb, STROKE_WIDTH, FILL_ALPHA | rgb);

        Set<BlockPos> renderedCanonical = new HashSet<>();

        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                LevelChunk chunk = level.getChunkSource().getChunk(cx, cz, ChunkStatus.FULL, false);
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
                    if (!renderedCanonical.add(canonicalPos)) {
                        continue;
                    }
                    BlockState canonicalState = level.getBlockState(canonicalPos);
                    if (!ChestOptInHelper.isOptedIn(level, canonicalPos, canonicalState, adapter)) {
                        continue;
                    }
                    AABB bounds = adapter.getHighlightBounds(level, canonicalPos, canonicalState);
                    if (!MagicStorageMath.isWithinRadius(playerRef, bounds, radius)) {
                        continue;
                    }
                    Gizmos.cuboid(bounds.inflate(BOUNDS_INFLATE), style);
                }
            }
        }
    }
}
