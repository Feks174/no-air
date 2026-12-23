package com.dontbreathe.item;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class FilterMaskItem extends ArmorItem {
    public FilterMaskItem(Holder<ArmorMaterial> material, Type type, Properties properties) {
        super(material, type, properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack mask = player.getItemInHand(hand);
        InteractionHand otherHand = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack filter = player.getItemInHand(otherHand);

        if (!filter.is(ModItems.GAS_MASK_FILTER.get())) {
            return InteractionResultHolder.pass(mask);
        }

        if (!level.isClientSide) {
            if (!mask.isDamageableItem() || mask.getDamageValue() <= 0) {
                player.displayClientMessage(Component.translatable("message.dontbreathe.filter_fresh"), true);
                return InteractionResultHolder.pass(mask);
            }
            mask.setDamageValue(0);
            filter.shrink(1);
            player.displayClientMessage(Component.translatable("message.dontbreathe.filter_replaced"), true);
        }
        player.swing(hand, true);
        return InteractionResultHolder.sidedSuccess(mask, level.isClientSide);
    }
}
