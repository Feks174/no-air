package com.dontbreathe.entity;

import com.dontbreathe.DontBreatheMod;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.function.Supplier;

public class ModEntities {
    public static void init() {
        // Forces class loading during mod construction so DeferredRegister entries register in time.
    }

    public static final DeferredHolder<EntityType<?>, EntityType<EntityGodyonysh>> GODYONYSH =
            DontBreatheMod.ENTITIES.register("godyonysh",
                    () -> EntityType.Builder.of(EntityGodyonysh::new, MobCategory.MONSTER)
                            .sized(1.4f, 3.0f)
                            .clientTrackingRange(10)
                            .build("godyonysh"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityMultiArmed>> MULTI_ARMED =
            DontBreatheMod.ENTITIES.register("multi_armed",
                    () -> EntityType.Builder.of(EntityMultiArmed::new, MobCategory.MONSTER)
                            .sized(1.0f, 2.0f)
                            .clientTrackingRange(10)
                            .build("multi_armed"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityMultiArmedBrute>> MULTI_ARMED_BRUTE =
            DontBreatheMod.ENTITIES.register("multi_armed_brute",
                    () -> EntityType.Builder.of(EntityMultiArmedBrute::new, MobCategory.MONSTER)
                            .sized(1.8f, 3.2f)
                            .clientTrackingRange(10)
                            .build("multi_armed_brute"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityBlackEyedStalker>> BLACK_EYED =
            DontBreatheMod.ENTITIES.register("black_eyed_stalker",
                    () -> EntityType.Builder.of(EntityBlackEyedStalker::new, MobCategory.MONSTER)
                            .sized(1.2f, 2.4f)
                            .clientTrackingRange(10)
                            .build("black_eyed_stalker"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityColossus>> COLOSSUS =
            DontBreatheMod.ENTITIES.register("colossus",
                    () -> EntityType.Builder.of(EntityColossus::new, MobCategory.MONSTER)
                            .sized(3.0f, 6.0f)
                            .clientTrackingRange(12)
                            .build("colossus"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityCultist>> CULTIST =
            DontBreatheMod.ENTITIES.register("cultist",
                    () -> EntityType.Builder.of(EntityCultist::new, MobCategory.MONSTER)
                            .sized(0.8f, 1.9f)
                            .clientTrackingRange(10)
                            .build("cultist"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityBandit>> BANDIT =
            DontBreatheMod.ENTITIES.register("bandit",
                    () -> EntityType.Builder.of(EntityBandit::new, MobCategory.MONSTER)
                            .sized(0.8f, 1.9f)
                            .clientTrackingRange(10)
                            .build("bandit"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityCannibal>> CANNIBAL =
            DontBreatheMod.ENTITIES.register("cannibal",
                    () -> EntityType.Builder.of(EntityCannibal::new, MobCategory.MONSTER)
                            .sized(0.8f, 1.9f)
                            .clientTrackingRange(10)
                            .build("cannibal"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityHunter>> HUNTER =
            DontBreatheMod.ENTITIES.register("hunter",
                    () -> EntityType.Builder.of(EntityHunter::new, MobCategory.MONSTER)
                            .sized(0.8f, 1.9f)
                            .clientTrackingRange(10)
                            .build("hunter"));

    public static AttributeSupplier.Builder godyonyshAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 80.0)
                .add(Attributes.MOVEMENT_SPEED, 0.35)
                .add(Attributes.ATTACK_DAMAGE, 12.0)
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8);
    }

    public static AttributeSupplier.Builder multiArmedAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.ATTACK_DAMAGE, 6.0)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    public static AttributeSupplier.Builder multiArmedBruteAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 120.0)
                .add(Attributes.MOVEMENT_SPEED, 0.22)
                .add(Attributes.ATTACK_DAMAGE, 15.0)
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9);
    }

    public static AttributeSupplier.Builder blackEyedAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 8.0)
                .add(Attributes.FOLLOW_RANGE, 20.0);
    }

    public static AttributeSupplier.Builder colossusAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 400.0)
                .add(Attributes.MOVEMENT_SPEED, 0.15)
                .add(Attributes.ATTACK_DAMAGE, 25.0)
                .add(Attributes.FOLLOW_RANGE, 48.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    public static AttributeSupplier.Builder humanoidAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 4.0)
                .add(Attributes.FOLLOW_RANGE, 16.0);
    }
}
