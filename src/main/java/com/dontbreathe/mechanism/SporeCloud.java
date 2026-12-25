package com.dontbreathe.mechanism;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.HashSet;
import java.util.Set;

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
            double dx = entity.getX() - (center.getX() + 0.5);
            double dz = entity.getZ() - (center.getZ() + 0.5);
            double dy = entity.getY() - center.getY();
            return dx * dx + dz * dz <= radius * radius && dy >= -3.0 && dy <= 6.0;
        }
    }

    public static void spawn(Level level, BlockPos center, double radius, int durationTicks) {
        double scaledRadius = radius * radiusFactor(level, center);
        int duration = Math.max(durationTicks, 400);
        UUID key = UUID.nameUUIDFromBytes(
                (level.dimension().location() + center.toShortString()).getBytes());
        CLOUDS.put(key, new CloudInstance(level, center, scaledRadius, duration));

        // Thick black smoke volume: stacked colored clouds at different heights
        for (int i = 0; i < 5; i++) {
            AreaEffectCloud visual = new AreaEffectCloud(level,
                    center.getX() + 0.5, center.getY() + 0.5 + i * 1.5, center.getZ() + 0.5);
            visual.setRadius((float) (scaledRadius * 1.2 * (1.0 - i * 0.15)));
            visual.setDuration(duration);
            visual.setWaitTime(0);
            visual.setParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 0xFF0A0A10));
            level.addFreshEntity(visual);
        }

        // Dense smoke core for volume
        AreaEffectCloud smoke = new AreaEffectCloud(level,
                center.getX() + 0.5, center.getY() + 1.5, center.getZ() + 0.5);
        smoke.setRadius((float) (scaledRadius * 1.2));
        smoke.setDuration(duration);
        smoke.setWaitTime(0);
        smoke.setParticle(ParticleTypes.LARGE_SMOKE);
        level.addFreshEntity(smoke);
    }

    private static double radiusFactor(Level level, BlockPos pos) {
        float temperature = level.getBiome(pos).value().getBaseTemperature();
        return temperature <= 0.2f ? 0.6 : 1.0; // smaller clouds in cold biomes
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

    private static boolean isAlliedMonster(LivingEntity entity) {
        return entity instanceof com.dontbreathe.entity.EntityGodyonysh
                || entity instanceof com.dontbreathe.entity.EntityMultiArmed
                || entity instanceof com.dontbreathe.entity.EntityMultiArmedBrute
                || entity instanceof com.dontbreathe.entity.EntityBlackEyedStalker
                || entity instanceof com.dontbreathe.entity.EntityColossus;
    }

    public static void damageLivingEntities() {
        Set<UUID> hit = new HashSet<>();
        for (CloudInstance cloud : CLOUDS.values()) {
            if (cloud.level.isClientSide) continue;
            AABB area = new AABB(cloud.center).inflate(cloud.radius + 1.0, 6.0, cloud.radius + 1.0);
            for (LivingEntity entity : cloud.level.getEntitiesOfClass(LivingEntity.class, area)) {
                if (hit.contains(entity.getUUID())) continue;
                if (entity.getType().is(EntityTypeTags.UNDEAD)) continue;
                if (isAlliedMonster(entity)) continue;
                if (cloud.contains(entity)) {
                    entity.hurt(entity.damageSources().magic(), 1.0f);
                    hit.add(entity.getUUID());
                }
            }
        }
    }
}
