package com.dontbreathe.client;

import com.dontbreathe.DontBreatheMod;
import com.dontbreathe.entity.ModEntities;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = DontBreatheMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public class ClientRendererRegistrar {
    private static final ResourceLocation ZOMBIE = ResourceLocation.withDefaultNamespace("textures/entity/zombie/zombie.png");
    private static final ResourceLocation ZOMBIE_VILLAGER = ResourceLocation.withDefaultNamespace("textures/entity/zombie_villager/zombie_villager.png");
    private static final ResourceLocation SKELETON = ResourceLocation.withDefaultNamespace("textures/entity/skeleton/skeleton.png");
    private static final ResourceLocation ENDERMAN = ResourceLocation.withDefaultNamespace("textures/entity/enderman/enderman.png");
    private static final ResourceLocation STEVE = ResourceLocation.withDefaultNamespace("textures/entity/player/wide/steve.png");
    private static final ResourceLocation ALEX = ResourceLocation.withDefaultNamespace("textures/entity/player/wide/alex.png");

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        // Godyonysh: emaciated tall stalker on long stilt-like limbs, skull head, 4 spear arms
        event.registerEntityRenderer(ModEntities.GODYONYSH.get(), ctx -> new ModMobRenderer<>(ctx,
                new ModMobModel.Props(2, true, 64, 32, 24, 20, 2, 6), SKELETON, 1.0f));
        // Multi-Armed: wiry creature with many long thin arms
        event.registerEntityRenderer(ModEntities.MULTI_ARMED.get(), ctx -> new ModMobRenderer<>(ctx,
                new ModMobModel.Props(2, false, 64, 32, 14, 18, 2, 6), ENDERMAN, 1.0f));
        event.registerEntityRenderer(ModEntities.MULTI_ARMED_BRUTE.get(), ctx -> new ModMobRenderer<>(ctx,
                new ModMobModel.Props(2, false, 64, 32, 14, 18, 2, 6), ENDERMAN, 1.5f));
        // Black-Eyed Stalker: dark tall figure
        event.registerEntityRenderer(ModEntities.BLACK_EYED.get(), ctx -> new ModMobRenderer<>(ctx,
                ModMobModel.Props.standard(), ENDERMAN, 1.1f));
        // Colossus: giant
        event.registerEntityRenderer(ModEntities.COLOSSUS.get(), ctx -> new ModMobRenderer<>(ctx,
                ModMobModel.Props.standard(), ZOMBIE, 3.0f));
        // Human factions
        event.registerEntityRenderer(ModEntities.CULTIST.get(), ctx -> new ModMobRenderer<>(ctx,
                ModMobModel.Props.standard(), ZOMBIE_VILLAGER, 1.0f));
        event.registerEntityRenderer(ModEntities.BANDIT.get(), ctx -> new ModMobRenderer<>(ctx,
                ModMobModel.Props.standard(), STEVE, 1.0f));
        event.registerEntityRenderer(ModEntities.CANNIBAL.get(), ctx -> new ModMobRenderer<>(ctx,
                ModMobModel.Props.standard(), ZOMBIE, 1.0f));
        event.registerEntityRenderer(ModEntities.HUNTER.get(), ctx -> new ModMobRenderer<>(ctx,
                ModMobModel.Props.standard(), ALEX, 1.0f));
    }
}
