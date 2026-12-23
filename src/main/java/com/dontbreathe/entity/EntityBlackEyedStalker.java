package com.dontbreathe.entity;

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

public class EntityBlackEyedStalker extends Monster {
    private int hypnotizeCooldown = 0;

    public EntityBlackEyedStalker(EntityType<? extends EntityBlackEyedStalker> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
        this.setCustomNameVisible(false);
        this.xpReward = 25;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return ModEntities.blackEyedAttributes();
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0, true));
        this.goalSelector.addGoal(2, new RandomStrollGoal(this, 0.5));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 12.0f));
        this.targetSelector.addGoal(0, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) return;
        if (this.hypnotizeCooldown > 0) this.hypnotizeCooldown--;

        LivingEntity target = this.getTarget();
        if (target != null && this.hypnotizeCooldown <= 0 && this.hasLineOfSight(target)
                && this.distanceTo(target) < 10.0 && this.distanceTo(target) > 3.0) {
            // Gaze hypnosis: darkness, blindness + slowness
            target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0));
            target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100, 0));
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1));
            this.hypnotizeCooldown = 200;
        }
    }
}
