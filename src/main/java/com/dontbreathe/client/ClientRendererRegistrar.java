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
    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(DontBreatheMod.MOD_ID, "textures/entity/" + name + ".png");
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        // Godyonysh: emaciated tall stalker on long stilt-like limbs, skull head, 4 spear arms
        event.registerEntityRenderer(ModEntities.GODYONYSH.get(), ctx -> new ModMobRenderer<>(ctx,
                new ModMobModel.Props(2, true, 64, 64, 24, 20, 2, 6), texture("godyonysh"), 1.0f));
        // Multi-Armed: wiry creature with many long thin arms
        event.registerEntityRenderer(ModEntities.MULTI_ARMED.get(), ctx -> new ModMobRenderer<>(ctx,
                new ModMobModel.Props(2, false, 64, 64, 14, 18, 2, 6), texture("multi_armed"), 1.0f));
        event.registerEntityRenderer(ModEntities.MULTI_ARMED_BRUTE.get(), ctx -> new ModMobRenderer<>(ctx,
                new ModMobModel.Props(2, false, 64, 64, 14, 18, 2, 6), texture("multi_armed_brute"), 1.5f));
        // Black-Eyed Stalker: dark tall figure with pale bead eyes
        event.registerEntityRenderer(ModEntities.BLACK_EYED.get(), ctx -> new ModMobRenderer<>(ctx,
                ModMobModel.Props.standard(), texture("black_eyed_stalker"), 1.1f));
        // Colossus: giant with glowing eyes
        event.registerEntityRenderer(ModEntities.COLOSSUS.get(), ctx -> new ModMobRenderer<>(ctx,
                ModMobModel.Props.standard(), texture("colossus"), 3.0f));
        // Human factions
        event.registerEntityRenderer(ModEntities.CULTIST.get(), ctx -> new ModMobRenderer<>(ctx,
                ModMobModel.Props.standard(), texture("cultist"), 1.0f));
        event.registerEntityRenderer(ModEntities.BANDIT.get(), ctx -> new ModMobRenderer<>(ctx,
                ModMobModel.Props.standard(), texture("bandit"), 1.0f));
        event.registerEntityRenderer(ModEntities.CANNIBAL.get(), ctx -> new ModMobRenderer<>(ctx,
                ModMobModel.Props.standard(), texture("cannibal"), 1.0f));
        event.registerEntityRenderer(ModEntities.HUNTER.get(), ctx -> new ModMobRenderer<>(ctx,
                ModMobModel.Props.standard(), texture("hunter"), 1.0f));
    }
}
