package com.dontbreathe.item;

import com.dontbreathe.DontBreatheMod;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

public class ModItems {
    public static void init() {
        // Forces class loading during mod construction so DeferredRegister entries register in time.
    }

    public static final DeferredItem<Item> GAS_MASK = DontBreatheMod.ITEMS.register("gas_mask",
            () -> new Item(new Item.Properties().stacksTo(1).durability(2400)));

    public static final DeferredItem<Item> GAS_MASK_FILTER = DontBreatheMod.ITEMS.register("gas_mask_filter",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> SCARF = DontBreatheMod.ITEMS.register("scarf",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> RESPIRATOR = DontBreatheMod.ITEMS.register("respirator",
            () -> new Item(new Item.Properties().stacksTo(1).durability(1200)));

    public static final DeferredItem<Item> BLACK_SLIME_BALL = DontBreatheMod.ITEMS.register("black_slime_ball",
            () -> new Item(new Item.Properties()));
}
