package com.dontbreathe.mechanism;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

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
        public int daysLeft = -1;
        public boolean gasMaskOn = false;
    }

    private static final Map<UUID, Infection> INFECTIONS = new HashMap<>();

    public static void init(IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener(InfectionSystem::onPlayerTick);
    }

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) return;
        if (player.tickCount % 20 != 0) return; // once per second

        Infection inf = INFECTIONS.computeIfAbsent(player.getUUID(), k -> new Infection());

        boolean inSpores = SporeCloud.isInSpores(player);
        boolean protectedByMask = isWearingGasMask(player);
        double tempFactor = TemperatureModifier.infectionSpeedFactor(player);

        if (inSpores && !protectedByMask) {
            if (inf.stage == Stage.CLEAN) {
                inf.stage = Stage.EXPOSED;
                inf.infectedAt = player.level().getGameTime();
                // Base incubation: 3 game days = 3 * 24000 ticks; cold biome extends it
                inf.daysLeft = (int) (3 * 24000L / tempFactor);
                player.displayClientMessage(
                        net.minecraft.network.chat.Component.translatable("message.dontbreathe.exposed"), true);
            }
        }

        if (inf.stage != Stage.CLEAN && inf.stage != Stage.DYING) {
            inf.daysLeft--;
            applySymptoms(player, inf);

            if (inf.daysLeft <= 0) {
                inf.stage = Stage.DYING;
                player.hurt(player.damageSources().magic(), 1000.0f);
                player.displayClientMessage(
                        net.minecraft.network.chat.Component.translatable("message.dontbreathe.dead"), true);
                INFECTIONS.remove(player.getUUID());
            }
        }
    }

    private static void applySymptoms(Player player, Infection inf) {
        long elapsed = player.level().getGameTime() - inf.infectedAt;
        double progress = 1.0 - ((double) inf.daysLeft / (3 * 24000L));

        if (progress > 0.33 && inf.stage == Stage.EXPOSED) {
            inf.stage = Stage.SYMPTOM_1;
            player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 200, 1));
            player.displayClientMessage(
                    net.minecraft.network.chat.Component.translatable("message.dontbreathe.symptom1"), true);
        } else if (progress > 0.66 && inf.stage == Stage.SYMPTOM_1) {
            inf.stage = Stage.SYMPTOM_2;
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 1));
            player.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));
            player.displayClientMessage(
                    net.minecraft.network.chat.Component.translatable("message.dontbreathe.symptom2"), true);
        }
    }

    private static boolean isWearingGasMask(Player player) {
        var helmet = player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD);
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
