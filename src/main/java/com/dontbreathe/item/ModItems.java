package com.dontbreathe.item;

import com.dontbreathe.DontBreatheMod;
import com.dontbreathe.entity.ModEntities;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;

public class ModItems {
    public static void init() {
        // Forces class loading during mod construction so DeferredRegister entries register in time.
    }

    public static final DeferredItem<Item> GAS_MASK = DontBreatheMod.ITEMS.register("gas_mask",
            () -> new FilterMaskItem(Holder.direct(ModArmorMaterials.GAS_MASK), ArmorItem.Type.HELMET, new Item.Properties().durability(2400)));

    public static final DeferredItem<Item> GAS_MASK_FILTER = DontBreatheMod.ITEMS.register("gas_mask_filter",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> RESPIRATOR = DontBreatheMod.ITEMS.register("respirator",
            () -> new FilterMaskItem(Holder.direct(ModArmorMaterials.RESPIRATOR), ArmorItem.Type.HELMET, new Item.Properties().durability(1200)));

    public static final DeferredItem<Item> BLACK_SLIME_BALL = DontBreatheMod.ITEMS.register("black_slime_ball",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> KNIFE = DontBreatheMod.ITEMS.register("knife",
            () -> new Item(new Item.Properties().attributes(ItemAttributeModifiers.builder()
                    .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(
                            ResourceLocation.fromNamespaceAndPath(DontBreatheMod.MOD_ID, "knife_damage"),
                            4.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                    .build())));

    public static final DeferredItem<Item> MOSIN_RIFLE = DontBreatheMod.ITEMS.register("mosin_rifle",
            () -> new FirearmItem(new Item.Properties(), 6.0, 1, 40, 5, 64.0));

    public static final DeferredItem<Item> DOUBLE_BARREL_SHOTGUN = DontBreatheMod.ITEMS.register("double_barrel_shotgun",
            () -> new FirearmItem(new Item.Properties(), 4.0, 6, 20, 2, 24.0));

    public static final DeferredItem<Item> SINGLE_SHOT_RIFLE = DontBreatheMod.ITEMS.register("single_shot_rifle",
            () -> new FirearmItem(new Item.Properties(), 5.0, 1, 30, 1, 48.0));

    public static final DeferredItem<Item> BULLET = DontBreatheMod.ITEMS.register("bullet",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> DARKNESS_ICON = DontBreatheMod.ITEMS.register("darkness_icon",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> GODYONYSH_SPAWN_EGG = DontBreatheMod.ITEMS.register("godyonysh_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.GODYONYSH, 0x2b2b2b, 0x6b8e23, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> MULTI_ARMED_SPAWN_EGG = DontBreatheMod.ITEMS.register("multi_armed_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.MULTI_ARMED, 0x4a3b2a, 0x8b5a2b, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> MULTI_ARMED_BRUTE_SPAWN_EGG = DontBreatheMod.ITEMS.register("multi_armed_brute_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.MULTI_ARMED_BRUTE, 0x2e1f14, 0xa0522d, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> BLACK_EYED_SPAWN_EGG = DontBreatheMod.ITEMS.register("black_eyed_stalker_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.BLACK_EYED, 0x0a0a0a, 0x1c1c1c, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> COLOSSUS_SPAWN_EGG = DontBreatheMod.ITEMS.register("colossus_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.COLOSSUS, 0x1a1a2e, 0xffd700, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> CULTIST_SPAWN_EGG = DontBreatheMod.ITEMS.register("cultist_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.CULTIST, 0x3d2b1f, 0xff8c00, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> BANDIT_SPAWN_EGG = DontBreatheMod.ITEMS.register("bandit_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.BANDIT, 0x2f2f2f, 0x8b0000, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> CANNIBAL_SPAWN_EGG = DontBreatheMod.ITEMS.register("cannibal_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.CANNIBAL, 0x4a2c2a, 0xd2691e, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> HUNTER_SPAWN_EGG = DontBreatheMod.ITEMS.register("hunter_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.HUNTER, 0x2e4a2e, 0x6b8e23, new Item.Properties()));
}
