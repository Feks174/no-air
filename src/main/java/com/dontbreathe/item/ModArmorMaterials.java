package com.dontbreathe.item;

import com.dontbreathe.DontBreatheMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.EnumMap;
import java.util.List;

public class ModArmorMaterials {
    public static final ArmorMaterial GAS_MASK = create("gas_mask", 2);
    public static final ArmorMaterial RESPIRATOR = create("respirator", 3);

    private static ArmorMaterial create(String name, int helmetDefense) {
        EnumMap<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorItem.Type.class);
        defense.put(ArmorItem.Type.HELMET, helmetDefense);
        return new ArmorMaterial(
                defense,
                9,
                SoundEvents.ARMOR_EQUIP_IRON,
                () -> Ingredient.of(ModItems.GAS_MASK_FILTER.get()),
                List.of(new ArmorMaterial.Layer(
                        ResourceLocation.fromNamespaceAndPath(DontBreatheMod.MOD_ID, name))),
                0.0f, 0.0f);
    }
}
