package com.magicstorage.logic;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Shared distance calculations used identically by server Quick Stack and client chest highlighting
 * so every highlighted chest is guaranteed to be within Quick Stack range.
 */
public final class MagicStorageMath {
    private MagicStorageMath() {
    }

    public static Vec3 getPlayerReferencePoint(Player player) {
        return player.position().add(0.0, player.getBbHeight() * 0.5, 0.0);
    }

    public static double distanceSqToBounds(Vec3 point, AABB bounds) {
        Vec3 center = bounds.getCenter();
        return point.distanceToSqr(center);
    }

    public static boolean isWithinRadius(Vec3 point, AABB bounds, int radiusBlocks) {
        double maxDistSq = (double) radiusBlocks * (double) radiusBlocks;
        return distanceSqToBounds(point, bounds) <= maxDistSq;
    }
}
