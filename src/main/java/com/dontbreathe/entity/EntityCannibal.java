package com.dontbreathe.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class EntityCannibal extends Monster {
    public EntityCannibal(EntityType<? extends EntityCannibal> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
        this.setCustomNameVisible(false);
        this.xpReward = 15;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return ModEntities.humanoidAttributes();
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0, true));
        this.goalSelector.addGoal(2, new RandomStrollGoal(this, 0.6));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 12.0f));
        this.targetSelector.addGoal(0, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, EntityCultist.class, true));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, EntityBandit.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, EntityHunter.class, true));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, EntityGodyonysh.class, true));
        this.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, EntityMultiArmed.class, true));
        this.targetSelector.addGoal(6, new NearestAttackableTargetGoal<>(this, EntityMultiArmedBrute.class, true));
        this.targetSelector.addGoal(7, new NearestAttackableTargetGoal<>(this, EntityBlackEyedStalker.class, true));
        this.targetSelector.addGoal(8, new NearestAttackableTargetGoal<>(this, EntityColossus.class, true));
    }
}
