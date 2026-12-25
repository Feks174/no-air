package com.dontbreathe.entity;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class EntityColossus extends Monster {
    private int screamCooldown = 0;

    public EntityColossus(EntityType<? extends EntityColossus> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
        this.setCustomNameVisible(false);
        this.xpReward = 200;
        this.noPhysics = false;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return ModEntities.colossusAttributes();
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 0.9, true));
        this.goalSelector.addGoal(2, new RandomStrollGoal(this, 0.4));
        this.targetSelector.addGoal(0, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, net.minecraft.world.entity.animal.Animal.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, net.minecraft.world.entity.animal.IronGolem.class, true));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, net.minecraft.world.entity.npc.Villager.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) return;
        if (this.screamCooldown > 0) this.screamCooldown--;

        if (this.screamCooldown <= 0) {
            boolean hit = false;
            for (Player player : this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(24.0))) {
                // Terrifying scream: nausea + blindness + wither in a wide radius
                player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 120, 0));
                player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
                player.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 0));
                hit = true;
            }
            if (hit) {
                this.level().playSound(null, this.blockPosition(), SoundEvents.WARDEN_NEARBY_CLOSE,
                        SoundSource.HOSTILE, 3.0f, 0.5f);
                this.screamCooldown = 300; // 15 seconds
            } else {
                this.screamCooldown = 60;
            }
        }
    }

    @Override
    public boolean isPushable() {
        return false;
    }
}
