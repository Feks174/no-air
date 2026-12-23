package com.dontbreathe.world;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;

import java.util.Random;

public class LocationLoot {
    public static void fillUsefulChest(RandomizableContainerBlockEntity chest, int seed) {
        chest.clearContent();
        Random random = new Random(seed);

        if (random.nextInt(3) == 0) {
            chest.setItem(0, new ItemStack(com.dontbreathe.item.ModItems.GAS_MASK.get()));
        }
        if (random.nextInt(2) == 0) {
            chest.setItem(1, new ItemStack(com.dontbreathe.item.ModItems.GAS_MASK_FILTER.get(), 1 + random.nextInt(2)));
        }
        chest.setItem(2, new ItemStack(net.minecraft.world.item.Items.BREAD, 1 + random.nextInt(3)));
        chest.setItem(3, new ItemStack(net.minecraft.world.item.Items.TORCH, 4 + random.nextInt(8)));
        if (random.nextInt(4) == 0) {
            chest.setItem(4, new ItemStack(net.minecraft.world.item.Items.IRON_SWORD));
        }
        chest.setItem(5, new ItemStack(net.minecraft.world.item.Items.ROTTEN_FLESH, random.nextInt(3)));
        chest.setItem(6, new ItemStack(net.minecraft.world.item.Items.STICK, 1 + random.nextInt(2)));
    }

    public static void fillJunkChest(RandomizableContainerBlockEntity chest, int seed) {
        chest.clearContent();
        Random random = new Random(seed);
        chest.setItem(0, new ItemStack(net.minecraft.world.item.Items.ROTTEN_FLESH, 1 + random.nextInt(4)));
        chest.setItem(1, new ItemStack(net.minecraft.world.item.Items.COBBLESTONE, random.nextInt(8)));
        chest.setItem(2, new ItemStack(net.minecraft.world.item.Items.STICK, random.nextInt(3)));
    }
}
