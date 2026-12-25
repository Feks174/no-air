package com.dontbreathe.entity;

import com.dontbreathe.mechanism.SporeCloud;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class EntityGodyonysh extends Monster {
    private static final EntityDataAccessor<Boolean> DATA_SPITTING =
            SynchedEntityData.defineId(EntityGodyonysh.class, EntityDataSerializers.BOOLEAN);

    private int spitCooldown = 0;
    private int attackCooldown = 0;
    private int ambientSmokeTimer = 0;

    public EntityGodyonysh(EntityType<? extends EntityGodyonysh> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
        this.setCustomNameVisible(false);
        this.xpReward = 50;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return ModEntities.godyonyshAttributes();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SPITTING, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2, true));
        this.goalSelector.addGoal(2, new RandomStrollGoal(this, 0.6));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 16.0f));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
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

        if (this.spitCooldown > 0) this.spitCooldown--;
        if (this.attackCooldown > 0) this.attackCooldown--;

        // Constant black smoke emission so the hazard is always visible around him
        if (this.ambientSmokeTimer <= 0) {
            SporeCloud.spawn(level(), this.blockPosition(), 3.0, 200);
            this.ambientSmokeTimer = 200;
        } else {
            this.ambientSmokeTimer--;
        }

        LivingEntity target = this.getTarget();
        if (target != null && this.spitCooldown <= 0 && this.distanceTo(target) < 12.0) {
            this.spitSpores();
            this.spitCooldown = 100; // 5 seconds
        }
    }

    private void spitSpores() {
        this.setSpitting(true);
        BlockPos pos = this.blockPosition();
        SporeCloud.spawn(level(), pos, 6.0, 200); // radius 6, duration 200 ticks
        this.level().playSound(null, pos, SoundEvents.WITCH_DRINK, SoundSource.HOSTILE, 1.0f, 0.6f);
    }

    @Override
    public boolean doHurtTarget(net.minecraft.world.entity.Entity target) {
        if (this.attackCooldown > 0) return false;
        boolean result = super.doHurtTarget(target);
        if (result && target instanceof LivingEntity living) {
            // Spear-limb pierces: extra damage + brief slowness
            living.hurt(this.damageSources().mobAttack(this), 6.0f);
            living.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
            this.attackCooldown = 20;
        }
        return result;
    }

    @Override
    protected void playStepSound(BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        this.playSound(SoundEvents.SPIDER_STEP, 0.8f, 0.7f);
    }

    public boolean isSpitting() {
        return this.entityData.get(DATA_SPITTING);
    }

    public void setSpitting(boolean value) {
        this.entityData.set(DATA_SPITTING, value);
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ZOMBIE_HURT;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() {
        return SoundEvents.ZOMBIE_DEATH;
    }
}
