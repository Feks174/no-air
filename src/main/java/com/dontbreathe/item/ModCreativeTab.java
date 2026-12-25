package com.dontbreathe.item;

import com.dontbreathe.DontBreatheMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeTab {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, DontBreatheMod.MOD_ID);

    public static void init() {
        // Forces class loading during mod construction so DeferredRegister entries register in time.
    }

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.dontbreathe.main"))
                    .icon(() -> new ItemStack(ModItems.DARKNESS_ICON.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.GAS_MASK.get());
                        output.accept(ModItems.GAS_MASK_FILTER.get());
                        output.accept(ModItems.RESPIRATOR.get());
                        output.accept(ModItems.BLACK_SLIME_BALL.get());
                        output.accept(ModItems.KNIFE.get());
                        output.accept(ModItems.MOSIN_RIFLE.get());
                        output.accept(ModItems.DOUBLE_BARREL_SHOTGUN.get());
                        output.accept(ModItems.SINGLE_SHOT_RIFLE.get());
                        output.accept(ModItems.BULLET.get());
                        output.accept(ModItems.GODYONYSH_SPAWN_EGG.get());
                        output.accept(ModItems.MULTI_ARMED_SPAWN_EGG.get());
                        output.accept(ModItems.MULTI_ARMED_BRUTE_SPAWN_EGG.get());
                        output.accept(ModItems.BLACK_EYED_SPAWN_EGG.get());
                        output.accept(ModItems.COLOSSUS_SPAWN_EGG.get());
                        output.accept(ModItems.CULTIST_SPAWN_EGG.get());
                        output.accept(ModItems.BANDIT_SPAWN_EGG.get());
                        output.accept(ModItems.CANNIBAL_SPAWN_EGG.get());
                        output.accept(ModItems.HUNTER_SPAWN_EGG.get());
                    })
                    .build());
}
