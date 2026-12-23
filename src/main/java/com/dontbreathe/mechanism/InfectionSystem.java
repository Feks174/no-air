package com.dontbreathe.mechanism;

import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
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
    }

    private static final long BASE_INFECTION_TICKS = 3 * 24000L; // 3 game days
    private static final Map<UUID, Infection> INFECTIONS = new HashMap<>();

    public static void init(IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener(InfectionSystem::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(InfectionSystem::onServerTick);
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        SporeCloud.tickAll();
    }

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) return;
        if (player.tickCount % 20 != 0) return; // once per second

        Infection inf = INFECTIONS.computeIfAbsent(player.getUUID(), k -> new Infection());

        boolean inSpores = SporeCloud.isInSpores(player);
        ItemStack mask = getGasMask(player);
        boolean protectedByMask = mask != null;
        double tempFactor = TemperatureModifier.infectionSpeedFactor(player);

        if (inSpores) {
            if (protectedByMask) {
                damageMask(player, mask);
            } else {
                // Black fog: darkness closes in when breathing spores unprotected
                player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0));
                if (inf.stage == Stage.CLEAN) {
                    inf.stage = Stage.EXPOSED;
                    inf.infectedAt = player.level().getGameTime();
                    inf.totalDurationTicks = (long) (BASE_INFECTION_TICKS / tempFactor);
                    inf.daysLeft = 3;
                    player.displayClientMessage(Component.translatable("message.dontbreathe.exposed"), true);
                }
            }
        }

        if (inf.stage != Stage.CLEAN && inf.stage != Stage.DYING) {
            // There is no cure for the black disease: Poison persists endlessly until death
            player.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0));

            long now = player.level().getGameTime();
            long remaining = inf.infectedAt + inf.totalDurationTicks - now;

            if (remaining <= 0) {
                inf.stage = Stage.DYING;
                player.hurt(player.damageSources().magic(), 1000.0f);
                player.displayClientMessage(Component.translatable("message.dontbreathe.dead"), true);
                INFECTIONS.remove(player.getUUID());
                return;
            }

            inf.daysLeft = (int) Math.ceil(remaining / 24000.0);
            double progress = 1.0 - ((double) remaining / inf.totalDurationTicks);
            applySymptoms(player, inf, progress);
        }
    }

    private static void applySymptoms(Player player, Infection inf, double progress) {
        if (progress > 0.66 && inf.stage == Stage.SYMPTOM_1) {
            inf.stage = Stage.SYMPTOM_2;
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 1));
            player.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));
            player.displayClientMessage(Component.translatable("message.dontbreathe.symptom2"), true);
        } else if (progress > 0.33 && inf.stage == Stage.EXPOSED) {
            inf.stage = Stage.SYMPTOM_1;
            player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 200, 1));
            player.displayClientMessage(Component.translatable("message.dontbreathe.symptom1"), true);
        }
    }

    private static ItemStack getGasMask(Player player) {
        ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
        if (helmet.is(com.dontbreathe.item.ModItems.GAS_MASK.get())
                || helmet.is(com.dontbreathe.item.ModItems.RESPIRATOR.get())) {
            return helmet;
        }
        return null;
    }

    private static void damageMask(Player player, ItemStack mask) {
        if (!mask.isDamageableItem()) return;
        int newDamage = mask.getDamageValue() + 1;
        if (newDamage >= mask.getMaxDamage()) {
            mask.shrink(1);
            player.displayClientMessage(Component.translatable("message.dontbreathe.mask_broken"), true);
        } else {
            mask.setDamageValue(newDamage);
        }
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
