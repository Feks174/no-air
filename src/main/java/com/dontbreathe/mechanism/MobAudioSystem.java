package com.dontbreathe.mechanism;

import com.dontbreathe.entity.EntityBlackEyedStalker;
import com.dontbreathe.entity.EntityColossus;
import com.dontbreathe.entity.EntityGodyonysh;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class MobAudioSystem {
    private static final Map<UUID, Long> LOOK_COOLDOWN = new HashMap<>();

    public static void init(IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener(MobAudioSystem::onServerTick);
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        if (event.getServer().getTickCount() % 100 != 0) return;
        long now = event.getServer().getTickCount();

        for (Player player : event.getServer().getPlayerList().getPlayers()) {
            if (player.level().isClientSide) continue;

            if (SporeCloud.isInSpores(player)) {
                player.level().playSound(null, player.blockPosition(), SoundEvents.WITCH_AMBIENT,
                        SoundSource.AMBIENT, 0.6f, 0.7f);
            }

            for (Monster mob : player.level().getEntitiesOfClass(Monster.class, player.getBoundingBox().inflate(16.0))) {
                if (!mob.getClass().getPackageName().equals("com.dontbreathe.entity")) continue;
                long last = LOOK_COOLDOWN.getOrDefault(player.getUUID(), 0L);
                if (now - last < 100) continue;

                Vec3 toMob = mob.getEyePosition().subtract(player.getEyePosition());
                if (toMob.length() > 16.0) continue;
                boolean lookingAtMob = player.getViewVector(1.0f).normalize().dot(toMob.normalize()) > 0.985;
                if (lookingAtMob && player.hasLineOfSight(mob)) {
                    player.level().playSound(null, mob.blockPosition(), soundFor(mob),
                            SoundSource.HOSTILE, 1.0f, 0.8f);
                    LOOK_COOLDOWN.put(player.getUUID(), now);
                }
            }
        }
    }

    private static SoundEvent soundFor(Mob mob) {
        if (mob instanceof EntityBlackEyedStalker) return SoundEvents.ENDERMAN_AMBIENT;
        if (mob instanceof EntityColossus) return SoundEvents.WARDEN_AMBIENT;
        if (mob instanceof EntityGodyonysh) return SoundEvents.SPIDER_AMBIENT;
        return SoundEvents.ZOMBIE_AMBIENT;
    }
}
