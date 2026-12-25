package com.dontbreathe.mechanism;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class InfectionSystem {
    public enum Stage {
        CLEAN, EXPOSED, SYMPTOM_1, SYMPTOM_2, DYING
    }

    public static class Infection {
        public Stage stage = Stage.CLEAN;
        public long infectedAt = -1;
        public long totalDurationTicks = -1;
        public int daysLeft = -1;
        public long nextSlimeDrop = -1;
    }

    private static final long BASE_INFECTION_TICKS = 3 * 24000L; // 3 game days until death
    private static final long INCUBATION_TICKS = 24000L; // 20 real minutes = 1 game day incubation
    private static final long SLIME_DROP_INTERVAL_TICKS = 12000L; // 10 real minutes
    private static final Map<UUID, Infection> INFECTIONS = new HashMap<>();

    public static void init(IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener(InfectionSystem::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(InfectionSystem::onServerTick);
        NeoForge.EVENT_BUS.addListener(InfectionSystem::onPlayerDeath);
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        SporeCloud.tickAll();
        if (event.getServer().getTickCount() % 40 == 0) {
            SporeCloud.damageLivingEntities();
        }
    }

    private static void onPlayerDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof Player player) {
            clearInfection(player);
        }
    }

    private static void clearInfection(Player player) {
        INFECTIONS.remove(player.getUUID());
        player.removeEffect(MobEffects.POISON);
        player.removeEffect(MobEffects.DARKNESS);
    }

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) return;
        if (player.tickCount % 20 != 0) return; // once per second

        Infection inf = INFECTIONS.computeIfAbsent(player.getUUID(), k -> new Infection());

        boolean inSpores = SporeCloud.isInSpores(player);
        boolean protectedByMask = isWearingGasMask(player);
        double tempFactor = TemperatureModifier.infectionSpeedFactor(player);

        if (inSpores) {
            // Black fog darkens the screen always, even with a gas mask worn
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0));
            if (!protectedByMask && inf.stage == Stage.CLEAN) {
                inf.stage = Stage.EXPOSED;
                inf.infectedAt = player.level().getGameTime();
                inf.totalDurationTicks = (long) (BASE_INFECTION_TICKS / tempFactor);
                inf.daysLeft = 3;
                inf.nextSlimeDrop = inf.infectedAt + SLIME_DROP_INTERVAL_TICKS;
                player.displayClientMessage(Component.translatable("message.dontbreathe.exposed"), true);
            }
        }

        if (inf.stage != Stage.CLEAN && inf.stage != Stage.DYING) {
            long now = player.level().getGameTime();
            long elapsed = now - inf.infectedAt;
            long remaining = inf.infectedAt + inf.totalDurationTicks - now;

            if (remaining <= 0) {
                inf.stage = Stage.DYING;
                player.hurt(player.damageSources().magic(), 1000.0f);
                player.displayClientMessage(Component.translatable("message.dontbreathe.dead"), true);
                INFECTIONS.remove(player.getUUID());
                return;
            }

            inf.daysLeft = (int) Math.ceil(remaining / 24000.0);

            if (now >= inf.nextSlimeDrop && player.isAlive()) {
                // Surviving the black disease periodically drops black slime and a cough
                player.drop(new ItemStack(com.dontbreathe.item.ModItems.BLACK_SLIME_BALL.get()), false);
                player.level().playSound(null, player.blockPosition(), SoundEvents.PANDA_SNEEZE,
                        SoundSource.PLAYERS, 1.0f, 0.7f);
                inf.nextSlimeDrop = now + SLIME_DROP_INTERVAL_TICKS;
            }

            if (elapsed >= INCUBATION_TICKS) {
                // There is no cure: Poison begins after incubation and grows every game day
                int amp = (int) ((elapsed - INCUBATION_TICKS) / 24000L);
                player.addEffect(new MobEffectInstance(MobEffects.POISON, 60, amp));
                applySymptoms(player, inf, amp);
            }
        }
    }

    private static void applySymptoms(Player player, Infection inf, int amp) {
        if (amp >= 2 && inf.stage == Stage.SYMPTOM_1) {
            inf.stage = Stage.SYMPTOM_2;
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 1));
            player.displayClientMessage(Component.translatable("message.dontbreathe.symptom2"), true);
        } else if (amp >= 1 && inf.stage == Stage.EXPOSED) {
            inf.stage = Stage.SYMPTOM_1;
            player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 200, 1));
            player.displayClientMessage(Component.translatable("message.dontbreathe.symptom1"), true);
        }
    }

    private static boolean isWearingGasMask(Player player) {
        var helmet = player.getItemBySlot(EquipmentSlot.HEAD);
        return helmet.is(com.dontbreathe.item.ModItems.GAS_MASK.get())
                || helmet.is(com.dontbreathe.item.ModItems.RESPIRATOR.get());
    }

    public static Stage getStage(Player player) {
        Infection inf = INFECTIONS.get(player.getUUID());
        return inf != null ? inf.stage : Stage.CLEAN;
    }

    public static int getDaysLeft(Player player) {
        Infection inf = INFECTIONS.get(player.getUUID());
        return inf != null ? inf.daysLeft : -1;
    }

    public static void cure(Player player) {
        INFECTIONS.remove(player.getUUID());
    }
}
