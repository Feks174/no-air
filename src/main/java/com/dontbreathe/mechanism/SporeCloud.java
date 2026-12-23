package com.dontbreathe.mechanism;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SporeCloud {
    private static final Map<UUID, CloudInstance> CLOUDS = new HashMap<>();

    public static class CloudInstance {
        public final BlockPos center;
        public final double radius;
        public int ticksLeft;
        public final Level level;

        public CloudInstance(Level level, BlockPos center, double radius, int durationTicks) {
            this.level = level;
            this.center = center;
            this.radius = radius;
            this.ticksLeft = durationTicks;
        }

        public boolean contains(net.minecraft.world.entity.Entity entity) {
            return entity.blockPosition().distSqr(center) <= radius * radius;
        }
    }

    public static void spawn(Level level, BlockPos center, double radius, int durationTicks) {
        UUID key = UUID.nameUUIDFromBytes(
                (level.dimension().location() + center.toShortString()).getBytes());
        CLOUDS.put(key, new CloudInstance(level, center, radius, durationTicks));

        AreaEffectCloud visual = new AreaEffectCloud(level,
                center.getX() + 0.5, center.getY() + 0.5, center.getZ() + 0.5);
        visual.setRadius((float) radius);
        visual.setDuration(durationTicks);
        visual.setWaitTime(0);
        visual.setParticle(ParticleTypes.SCULK_SOUL);
        level.addFreshEntity(visual);
    }

    public static void tickAll() {
        CLOUDS.values().removeIf(cloud -> {
            cloud.ticksLeft--;
            return cloud.ticksLeft <= 0 || cloud.level.isClientSide;
        });
    }

    public static boolean isInSpores(net.minecraft.world.entity.Entity entity) {
        for (CloudInstance cloud : CLOUDS.values()) {
            if (cloud.level == entity.level() && cloud.contains(entity)) {
                return true;
            }
        }
        return false;
    }

    public static int activeClouds() {
        return CLOUDS.size();
    }
}
