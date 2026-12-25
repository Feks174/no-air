package com.dontbreathe.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class FirearmItem extends Item {
    private final double damage;
    private final int pellets;
    private final int cooldownTicks;
    private final int magazineSize;
    private final double range;

    public FirearmItem(Properties properties, double damage, int pellets, int cooldownTicks, int magazineSize, double range) {
        super(properties);
        this.damage = damage;
        this.pellets = pellets;
        this.cooldownTicks = cooldownTicks;
        this.magazineSize = magazineSize;
        this.range = range;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        CompoundTag tag = getTag(stack);
        if (!tag.contains("Ammo")) {
            tag.putInt("Ammo", magazineSize);
            setTag(stack, tag);
        }
        int ammo = tag.getInt("Ammo");

        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.pass(stack);
        }

        if (ammo <= 0) {
            if (!level.isClientSide) {
                if (countBullets(player) < magazineSize) {
                    player.displayClientMessage(Component.translatable("message.dontbreathe.no_ammo"), true);
                    return InteractionResultHolder.pass(stack);
                }
                consumeBullets(player, magazineSize);
                tag.putInt("Ammo", magazineSize);
                setTag(stack, tag);
                level.playSound(null, player.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.8f, 1.0f);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        player.getCooldowns().addCooldown(this, cooldownTicks);
        tag.putInt("Ammo", ammo - 1);
        setTag(stack, tag);
        if (!level.isClientSide) {
            fire(level, player);
            level.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_LARGE_BLAST,
                    SoundSource.PLAYERS, 1.0f, 1.2f);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private void fire(Level level, Player player) {
        Vec3 start = player.getEyePosition();
        Vec3 baseDirection = player.getViewVector(1.0f).normalize();
        for (int i = 0; i < pellets; i++) {
            Vec3 direction = baseDirection;
            if (pellets > 1) {
                direction = baseDirection.add(new Vec3(
                        (player.getRandom().nextDouble() - 0.5) * 0.12,
                        (player.getRandom().nextDouble() - 0.5) * 0.12,
                        (player.getRandom().nextDouble() - 0.5) * 0.12)).normalize();
            }
            Vec3 end = start.add(direction.scale(range));
            BlockHitResult blockHit = level.clip(new ClipContext(start, end,
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            double maxDistance = blockHit.getType() == HitResult.Type.MISS
                    ? range : start.distanceTo(blockHit.getLocation());
            LivingEntity target = findTarget(level, player, start, direction, maxDistance);
            if (target != null) {
                target.hurt(player.damageSources().playerAttack(player), (float) damage);
            }
        }
    }

    private LivingEntity findTarget(Level level, Player player, Vec3 start, Vec3 direction, double maxDistance) {
        AABB area = new AABB(start, start.add(direction.scale(maxDistance))).inflate(2.0);
        LivingEntity best = null;
        double bestDistance = maxDistance;
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area,
                candidate -> candidate != player && candidate.isAlive())) {
            Vec3 toEntity = entity.getEyePosition().subtract(start);
            double along = toEntity.dot(direction);
            if (along < 0 || along > bestDistance) continue;
            double distance = toEntity.subtract(direction.scale(along)).length();
            if (distance <= entity.getBbWidth() * 0.5 + 0.5) {
                best = entity;
                bestDistance = along;
            }
        }
        return best;
    }

    private static CompoundTag getTag(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    private static void setTag(ItemStack stack, CompoundTag tag) {
        CustomData.set(DataComponents.CUSTOM_DATA, stack, tag);
    }

    private static int countBullets(Player player) {
        int count = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(ModItems.BULLET.get())) {
                count += stack.getCount();
            }
        }
        return count;
    }

    private static void consumeBullets(Player player, int amount) {
        int remaining = amount;
        for (int i = 0; i < player.getInventory().getContainerSize() && remaining > 0; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(ModItems.BULLET.get())) {
                int taken = Math.min(remaining, stack.getCount());
                stack.shrink(taken);
                remaining -= taken;
            }
        }
    }
}
